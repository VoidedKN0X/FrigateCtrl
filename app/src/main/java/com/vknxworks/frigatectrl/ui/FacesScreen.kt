package com.vknxworks.frigatectrl.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vknxworks.frigatectrl.App
import com.vknxworks.frigatectrl.R
import com.vknxworks.frigatectrl.data.AuthException
import com.vknxworks.frigatectrl.data.FaceAttempt
import com.vknxworks.frigatectrl.data.FaceLibrary
import com.vknxworks.frigatectrl.data.Faces
import com.vknxworks.frigatectrl.sideInsets
import com.vknxworks.frigatectrl.ui.components.linesAt
import com.vknxworks.frigatectrl.ui.components.CtrlAlertDialog
import com.vknxworks.frigatectrl.ui.components.CtrlBottomSheet
import com.vknxworks.frigatectrl.ui.components.CtrlListRow
import com.vknxworks.frigatectrl.ui.components.CtrlSectionLabel
import com.vknxworks.frigatectrl.ui.components.CtrlSquareButton
import com.vknxworks.frigatectrl.ui.components.CtrlSubTopBar
import com.vknxworks.frigatectrl.ui.components.ctrlFieldColors
import com.vknxworks.frigatectrl.ui.theme.CtrlColors
import com.vknxworks.frigatectrl.ui.theme.CtrlShape
import com.vknxworks.frigatectrl.ui.theme.CtrlType
import com.vknxworks.frigatectrl.ui.theme.pulseBackground
import kotlinx.coroutines.launch

/**
 * Frigate's face library: the people it recognises with the pictures it learnt them from, and the faces it saw
 * lately, which you can give a name. Everything here is the server's own library; nothing is kept on the phone.
 */
@Composable
fun FacesScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val texts = LocalResources.current
    val scope = rememberCoroutineScope()
    var library by remember { mutableStateOf<FaceLibrary?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var loadFailed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    // Which person is open; null is the overview.
    var person by rememberSaveable { mutableStateOf<String?>(null) }
    var naming by remember { mutableStateOf<Naming?>(null) }
    // Kept as plain names so an open sheet is still there after the phone is turned.
    var pictureFile by rememberSaveable { mutableStateOf<String?>(null) }
    var attemptFile by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingPerson by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(reload) {
        try {
            library = App.api.faces()
            // Only a message about loading is cleared by loading; what the server said to a change stays until the next change.
            if (loadFailed) { error = null; loadFailed = false }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            error = e.message ?: texts.getString(R.string.faces_load_failed)
            loadFailed = true
        }
    }

    /** Runs a change on the server, then reads the library again; a refusal is shown as the server worded it. */
    fun change(done: () -> Unit = {}, block: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                block()
                // Read the library before the page moves on, so a renamed person's page finds them under the new name.
                runCatching { App.api.faces() }.onSuccess { library = it }
                done()
                error = null
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                error = if (e is AuthException) e.message else texts.getString(R.string.faces_change_failed, e.message ?: "")
            }
            busy = false
            reload++
        }
    }

    val lib = library
    val attempt = attemptFile?.let { f -> lib?.attempts?.firstOrNull { it.file == f } }
    val picture = pictureFile?.let { f -> person?.let { p -> lib?.people?.firstOrNull { it.name == p }?.takeIf { f in it.images }?.let { p to f } } }
    val open = person?.let { n -> lib?.people?.firstOrNull { it.name == n } }
    if (person != null) BackHandler { person = null }
    // The person was renamed or removed elsewhere: back to the overview.
    LaunchedEffect(lib, person) { if (lib != null && person != null && open == null) person = null }

    Column(Modifier.fillMaxSize().pulseBackground().windowInsetsPadding(sideInsets())) {
        CtrlSubTopBar(
            title = open?.name ?: stringResource(R.string.faces_title),
            onBack = { if (person != null) person = null else onBack() },
            backIcon = Icons.AutoMirrored.Outlined.ArrowBack,
            backDescription = stringResource(R.string.back),
            subtitle = if (open != null) ({
                Text(pluralStringResource(R.plurals.faces_pictures, open.images.size, open.images.size), style = CtrlType.Mono, color = CtrlColors.Muted)
            }) else null,
            actions = {
                if (open != null) {
                    CtrlSquareButton(Icons.Outlined.DriveFileRenameOutline, stringResource(R.string.faces_rename), { naming = Naming.Rename(open.name) }, enabled = !busy)
                    Spacer(Modifier.size(8.dp))
                    CtrlSquareButton(Icons.Outlined.Delete, stringResource(R.string.faces_delete_person), { deletingPerson = open.name }, enabled = !busy)
                } else if (lib != null) {
                    CtrlSquareButton(Icons.Outlined.PersonAdd, stringResource(R.string.faces_add_person), { naming = Naming.Create }, enabled = !busy)
                }
            },
        )
        val problem = error
        if (problem != null) {
            Text(problem, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        when {
            lib == null && problem == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CtrlColors.Accent) }
            lib == null -> TextButton({ App.api.allowSignIn(); error = null; reload++ }, Modifier.padding(horizontal = 12.dp)) { Text(stringResource(R.string.retry)) }
            open != null -> FaceGrid(
                files = open.images,
                folder = open.name,
                empty = stringResource(R.string.faces_person_empty),
                caption = { null },
                onTap = { pictureFile = it },
            )
            else -> Overview(lib, onPerson = { person = it }, onAttempt = { attemptFile = it.file })
        }
    }

    naming?.let { n ->
        val taken = lib?.people?.map { it.name.lowercase() }.orEmpty()
        NameDialog(
            title = stringResource(if (n is Naming.Rename) R.string.faces_rename else R.string.faces_add_person),
            initial = (n as? Naming.Rename)?.old.orEmpty(),
            taken = taken,
            onDismiss = { naming = null },
        ) { name ->
            naming = null
            when (n) {
                is Naming.Rename -> change({ if (person == n.old) person = name }) { App.api.renameFace(n.old, name) }
                is Naming.Create -> change { App.api.createFace(name) }
                is Naming.ForAttempt -> change { App.api.createFace(name); App.api.classifyFace(n.file, name) }
            }
        }
    }

    deletingPerson?.let { name ->
        val files = lib?.people?.firstOrNull { it.name == name }?.images.orEmpty()
        CtrlAlertDialog(
            onDismissRequest = { deletingPerson = null },
            icon = { Icon(Icons.Outlined.Delete, null) },
            title = { Text(stringResource(R.string.faces_delete_person_title, name)) },
            text = { Text(pluralStringResource(R.plurals.faces_delete_person_body, files.size, files.size), modifier = Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = {
                TextButton({
                    deletingPerson = null
                    change({ person = null }) { App.api.deleteFaceImages(name, files) }
                }, enabled = files.isNotEmpty()) { Text(stringResource(R.string.lock_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton({ deletingPerson = null }) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
        )
    }

    picture?.let { (folder, file) ->
        CtrlBottomSheet(onDismissRequest = { pictureFile = null }, fullHeight = true) {
            // The picture is kept small enough for the delete button to be in view when the sheet opens; the rest scrolls.
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                FacePicture(folder, file, Modifier.size(200.dp).align(Alignment.CenterHorizontally))
                Text(stringResource(R.string.faces_picture_hint, folder), style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted)
                TextButton({ pictureFile = null; change { App.api.deleteFaceImages(folder, listOf(file)) } }, enabled = !busy) {
                    Text(stringResource(R.string.faces_delete_picture), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    attempt?.let { a ->
        CtrlBottomSheet(onDismissRequest = { attemptFile = null }, fullHeight = true) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp),
            ) {
                FacePicture(Faces.TRAIN, a.file, Modifier.size(160.dp).align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(12.dp))
                Text(attemptCaption(a) ?: stringResource(R.string.faces_unknown), style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted)
                Spacer(Modifier.height(14.dp))
                CtrlSectionLabel(stringResource(R.string.faces_who))
                // First, so it is in view however many people there are.
                CtrlListRow(
                    stringResource(R.string.faces_someone_new),
                    divider = false,
                    onClick = { attemptFile = null; naming = Naming.ForAttempt(a.file) },
                    leading = { Icon(Icons.Outlined.PersonAdd, null, tint = CtrlColors.AccentText) },
                )
                lib?.people.orEmpty().forEach { p ->
                    CtrlListRow(p.name, onClick = { attemptFile = null; change { App.api.classifyFace(a.file, p.name) } })
                }
                Spacer(Modifier.height(6.dp))
                TextButton({ attemptFile = null; change { App.api.deleteFaceImages(Faces.TRAIN, listOf(a.file)) } }, enabled = !busy) {
                    Text(stringResource(R.string.faces_delete_attempt), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private sealed interface Naming {
    data object Create : Naming
    data class Rename(val old: String) : Naming
    data class ForAttempt(val file: String) : Naming
}

@Composable
private fun attemptCaption(a: FaceAttempt): String? {
    val guess = a.guess ?: return null
    val percent = a.score?.let { (it * 100).toInt().coerceIn(0, 100) }
    return if (percent != null) stringResource(R.string.faces_guess_score, guess, percent) else guess
}

/** People first (one row each), then the faces Frigate saw lately as a grid. */
@Composable
private fun Overview(lib: FaceLibrary, onPerson: (String) -> Unit, onAttempt: (FaceAttempt) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(104.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
        if (lib.isEmpty) item(span = { GridItemSpan(maxLineSpan) }) {
            Text(stringResource(R.string.faces_empty), style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted, modifier = Modifier.padding(vertical = 12.dp))
        }
        if (lib.people.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { CtrlSectionLabel(stringResource(R.string.faces_people)) }
            items(lib.people, key = { "p:" + it.name }, span = { GridItemSpan(maxLineSpan) }) { p ->
                CtrlListRow(
                    p.name,
                    subtitle = pluralStringResource(R.plurals.faces_pictures, p.images.size, p.images.size),
                    divider = false,
                    onClick = { onPerson(p.name) },
                    leading = {
                        val first = p.images.firstOrNull()
                        if (first != null) FacePicture(p.name, first, Modifier.size(48.dp))
                        else Box(Modifier.size(48.dp).clip(CtrlShape.Field).background(CtrlColors.Surface), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Face, null, tint = CtrlColors.Muted) }
                    },
                )
            }
        }
        if (lib.attempts.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(top = 10.dp)) {
                    CtrlSectionLabel(stringResource(R.string.faces_recent))
                    Text(stringResource(R.string.faces_recent_hint), style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted, modifier = Modifier.padding(top = 4.dp))
                }
            }
            items(lib.attempts, key = { "a:" + it.file }) { a ->
                val caption = attemptCaption(a) ?: stringResource(R.string.faces_unknown)
                Column(Modifier.clickable { onAttempt(a) }.semantics(mergeDescendants = true) { contentDescription = caption }) {
                    FacePicture(Faces.TRAIN, a.file, Modifier.fillMaxWidth().aspectRatio(1f))
                    Text(caption, style = CtrlType.Mono, color = if (a.guess != null) CtrlColors.Text else CtrlColors.Muted, maxLines = linesAt(2), overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun FaceGrid(files: List<String>, folder: String, empty: String, caption: @Composable (String) -> String?, onTap: (String) -> Unit) {
    if (files.isEmpty()) {
        Text(empty, style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(104.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
        items(files, key = { it }) { f ->
            val description = stringResource(R.string.faces_picture_of, folder)
            Column(Modifier.clickable { onTap(f) }.semantics(mergeDescendants = true) { contentDescription = description }) {
                FacePicture(folder, f, Modifier.fillMaxWidth().aspectRatio(1f))
                caption(f)?.let { Text(it, style = CtrlType.Mono, color = CtrlColors.Muted, maxLines = linesAt(1), overflow = TextOverflow.Ellipsis) }
            }
        }
    }
}

@Composable
private fun FacePicture(folder: String, file: String, modifier: Modifier) {
    Box(modifier.clip(CtrlShape.Field).background(CtrlColors.Surface).border(1.dp, CtrlColors.Outline, CtrlShape.Field)) {
        RemoteImage(App.api.faceImageUrl(folder, file), Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    }
}

@Composable
private fun NameDialog(title: String, initial: String, taken: List<String>, onDismiss: () -> Unit, onName: (String) -> Unit) {
    // The cursor starts after the name, so typing adds to it.
    var field by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(initial, androidx.compose.ui.text.TextRange(initial.length))) }
    val name = field.text
    val clean = name.trim()
    val exists = clean.lowercase() in taken && !clean.equals(initial, ignoreCase = true)
    val ok = Faces.nameOk(clean) && !exists && clean != initial
    CtrlAlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Face, null) },
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = field, onValueChange = { field = if (it.text.length <= 64) it else it.copy(text = it.text.take(64)) }, singleLine = true,
                label = { Text(stringResource(R.string.faces_name)) },
                isError = clean.isNotEmpty() && !ok && clean != initial,
                supportingText = {
                    when {
                        exists -> Text(stringResource(R.string.faces_name_taken))
                        clean.isNotEmpty() && !Faces.nameOk(clean) -> Text(stringResource(R.string.faces_name_invalid))
                    }
                },
                shape = CtrlShape.Field, colors = ctrlFieldColors(), modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton({ onName(clean) }, enabled = ok) { Text(stringResource(R.string.faces_save)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
    )
}
