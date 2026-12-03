package io.github.revocx35.reddify.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.revocx35.reddify.core.WrappedResponse
import io.github.revocx35.reddify.ui.Chip
import io.github.revocx35.reddify.ui.Cover
import io.github.revocx35.reddify.ui.ErrorBox
import io.github.revocx35.reddify.ui.Loading
import io.github.revocx35.reddify.ui.LocalEnv
import io.github.revocx35.reddify.ui.RIcon
import io.github.revocx35.reddify.ui.SectionTitle
import io.github.revocx35.reddify.ui.TrackRow
import io.github.revocx35.reddify.ui.theme.R
import io.github.revocx35.reddify.ui.theme.RIcons
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Calendar
import java.util.TimeZone

/** The phone's offset east of UTC in minutes, as the server wants it. */
private fun tzMinutes(): Int = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60_000

private fun num(n: Number): String = NumberFormat.getIntegerInstance().format(n)

private fun fmtDay(iso: String): String =
    runCatching { LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)) }.getOrDefault(iso)

private fun hourLabel(h: Int): String = "%02d:00".format(h)

private fun peakHour(hours: List<Int>): Int = hours.indices.maxByOrNull { hours[it] } ?: 0

private val MONTHS = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

/** Wrapped season (December, and the first half of January for last year): Home shows a banner. Null otherwise. */
fun wrappedSeason(now: Calendar = Calendar.getInstance()): Int? = when {
    now.get(Calendar.MONTH) == Calendar.DECEMBER -> now.get(Calendar.YEAR)
    now.get(Calendar.MONTH) == Calendar.JANUARY && now.get(Calendar.DAY_OF_MONTH) <= 15 -> now.get(Calendar.YEAR) - 1
    else -> null
}

val wrappedBrush = Brush.linearGradient(listOf(R.wrapViolet, R.accent, R.wrapOrange))

/** Home's banner during Wrapped season. */
@Composable
fun WrappedBanner() {
    val env = LocalEnv.current
    val year = wrappedSeason() ?: return
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(wrappedBrush)
            .clickable { env.nav("wrapped/$year") }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RIcon(RIcons.sparkle, 26.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Your $year Wrapped is here", color = R.text, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("Your top songs, artists and listening personality", color = R.text.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
        RIcon(RIcons.forward, 20.dp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WrappedScreen(initialYear: Int) {
    val env = LocalEnv.current
    var year by rememberSaveable { mutableIntStateOf(if (initialYear > 0) initialYear else Calendar.getInstance().get(Calendar.YEAR)) }
    val r = rememberLoad("wrapped", year) { env.graph.api.value.wrapped(year, tzMinutes()) }
    var story by rememberSaveable { mutableStateOf(false) }
    val w = r.data
    LazyColumn(contentPadding = bottomPad) {
        item {
            Column(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(0f to R.wrapViolet, 0.45f to R.accentDim, 1f to R.panel)).statusBarsPadding()
                    .padding(bottom = 12.dp),
            ) {
                BackRow()
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR YEAR IN MUSIC", color = R.text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text("$year Wrapped", color = R.text, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 46.sp)
                    if (w != null) {
                        Text(
                            if (w.plays > 0) "${num(w.minutes)} minutes · ${num(w.plays)} plays · ${num(w.songs)} songs · ${num(w.artists)} artists"
                            else "Nothing played in ${w.year} yet. Songs count once they play for 30 seconds.",
                            color = R.sub, style = MaterialTheme.typography.bodyMedium,
                        )
                        if (w.years.size > 1) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                w.years.forEach { y -> Chip("$y", y == w.year) { year = y } }
                            }
                        }
                        if (w.plays > 0) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { story = true }, colors = ButtonDefaults.buttonColors(containerColor = R.accent, contentColor = Color.Black)) {
                                    RIcon(RIcons.sparkle, 18.dp, tint = Color.Black)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play your story", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { env.player.playList(w.topTracks.map { it.track }, 0, "Top songs ${w.year}", "wrapped-${w.year}") }) {
                                    RIcon(RIcons.play, 18.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play top songs", color = R.text)
                                }
                                OutlinedButton(onClick = {
                                    env.graph.playlists.create(w.topTracks.map { it.track.id }, "Your Top Songs ${w.year}") { env.nav("my/${it.id}") }
                                }) {
                                    RIcon(RIcons.playlistAdd, 18.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save as playlist", color = R.text)
                                }
                            }
                        }
                    }
                }
            }
        }
        when {
            r.error != null && w == null -> item { ErrorBox(r.error, r.reload) }
            w == null -> item { Loading() }
            w.plays > 0 -> {
                item { Stats(w) }
                item { Personality(w) }
                item { SectionTitle("Top artists") }
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 12.dp)) {
                        itemsIndexed(w.topArtists, key = { i, a -> "a$i:${a.artist.id}" }) { i, a ->
                            Column(
                                Modifier.width(130.dp).clickable(enabled = a.artist.id.isNotEmpty()) { env.nav("artist/${a.artist.id}") }.padding(4.dp),
                            ) {
                                Box {
                                    Cover(a.image, a.trackId, 122.dp, CircleShape)
                                    Box(Modifier.align(Alignment.BottomStart).size(28.dp).clip(CircleShape).background(R.accent), contentAlignment = Alignment.Center) {
                                        Text("${i + 1}", color = Color.Black, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(a.artist.name, color = R.text, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${num(a.minutes)} min", color = R.sub, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item { SectionTitle("Top songs") }
                val tracks = w.topTracks.map { it.track }
                itemsIndexed(tracks.take(20), key = { i, t -> "t$i:${t.id}" }) { i, t -> TrackRow(t, tracks, i, "Top songs ${w.year}", "wrapped-${w.year}", number = i + 1) }
                if (w.topAlbums.isNotEmpty()) {
                    item { SectionTitle("Top albums") }
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 12.dp)) {
                            items(w.topAlbums, key = { "al:${it.album.id}" }) { a ->
                                Column(Modifier.width(140.dp).clickable { env.nav("album/${a.album.id}") }.padding(4.dp)) {
                                    Cover(a.cover, a.trackId, 132.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(a.album.name, color = R.text, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${a.artist} · ${a.plays} plays", color = R.sub, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                item { SectionTitle("Minutes by month") }
                item { Bars(w.months.map { it.toFloat() }, MONTHS) }
                item { SectionTitle("When you listen") }
                item { Bars(w.hours.map { it.toFloat() }, List(24) { if (it % 6 == 0) "$it" else "" }) }
                item {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        w.firstTrack?.let { Text("Your first song of ${w.year}: ${it.name} by ${it.artistLine}.", color = R.sub, style = MaterialTheme.typography.bodySmall) }
                        w.topDay?.let { Text("Biggest day: ${fmtDay(it.date)} (${num(it.minutes)} minutes).", color = R.sub, style = MaterialTheme.typography.bodySmall) }
                        Text("Built from what you played in Reddify (a song counts after 30 seconds). Your Spotify account is not read or changed.", color = R.muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    if (story && w != null && w.plays > 0) {
        // A dialog covers the whole window, including the mini player and the bottom navigation.
        Dialog(
            onDismissRequest = { story = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) { Stories(w) { story = false } }
    }
}

@Composable
private fun Stats(w: WrappedResponse) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat(num(w.minutes), "minutes", Modifier.weight(1f))
            Stat(num(w.songs), "songs", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat(num(w.artists), "artists", Modifier.weight(1f))
            Stat("${w.longestStreak}", if (w.longestStreak == 1) "day streak" else "days in a row", Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(n: String, label: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(8.dp)).background(R.elev).padding(16.dp)) {
        Text(n, color = R.text, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(label, color = R.sub, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Personality(w: WrappedResponse) {
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(listOf(R.wrapNight, R.accentDim))).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RIcon(RIcons.sparkle, 34.dp)
        Spacer(Modifier.width(14.dp))
        Column {
            Text("LISTENING PERSONALITY", color = R.sub, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(w.personality.name, color = R.text, style = MaterialTheme.typography.headlineMedium)
            Text(w.personality.description, color = R.sub, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Bars(values: List<Float>, labels: List<String>) {
    val max = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
    Row(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(150.dp).clip(RoundedCornerShape(8.dp)).background(R.elev).padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        values.forEachIndexed { i, v ->
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f, fill = true).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight((v / max).coerceIn(0.015f, 1f)).clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)).background(R.accent))
                }
                Text(labels.getOrElse(i) { "" }, color = R.sub, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}

/* ------------------------------------------------------------------- stories */

private class Slide(val key: String, val tone: Int, val body: @Composable () -> Unit)

private val TONES = listOf(
    listOf(R.accent, R.wrapDeep),
    listOf(R.wrapOrange, R.accentDim),
    listOf(R.wrapViolet, R.accent),
    listOf(R.wrapNight, R.accentDim),
)

private const val SLIDE_MS = 7000L

@Composable
private fun Kicker(text: String) = Text(text.uppercase(), color = R.text, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, textAlign = TextAlign.Center)

@Composable
private fun Huge(text: String) = Text(text, color = R.text, fontSize = 84.sp, lineHeight = 86.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)

@Composable
private fun Title(text: String) = Text(text, color = R.text, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)

@Composable
private fun Lead(text: String) = Text(text, color = R.text, fontSize = 18.sp, textAlign = TextAlign.Center)

@Composable
private fun Small(text: String) = Text(text, color = R.text.copy(alpha = 0.85f), fontSize = 15.sp, textAlign = TextAlign.Center)

@Composable
private fun RankList(rows: List<Triple<String, String, Pair<String?, String>>>, round: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        rows.forEachIndexed { i, (name, sub, img) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}", color = R.text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                Spacer(Modifier.width(12.dp))
                Cover(img.first, img.second, 56.dp, if (round) CircleShape else RoundedCornerShape(4.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(name, color = R.text, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(sub, color = R.text.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

private fun slidesFor(w: WrappedResponse): List<Slide> {
    val s = mutableListOf<Slide>()
    s += Slide("intro", 0) {
        Kicker("Reddify Wrapped"); Huge("${w.year}"); Lead("Your year in music, from everything you played here.")
    }
    s += Slide("minutes", 1) {
        Kicker("You listened for"); Huge(num(w.minutes))
        Lead("minutes. That's ${num(w.plays)} plays of ${num(w.songs)} different songs.")
        w.topDay?.let { Small("Your biggest day was ${fmtDay(it.date)}: ${num(it.minutes)} minutes.") }
    }
    w.topTracks.firstOrNull()?.let { top ->
        s += Slide("song", 2) {
            Kicker("Your top song")
            Cover(top.track.cover, top.track.id, 240.dp)
            Title(top.track.name)
            Lead("${top.track.artistLine} · played ${top.plays} ${if (top.plays == 1) "time" else "times"}")
        }
    }
    if (w.topTracks.size > 1) s += Slide("songs", 3) {
        Kicker("Your top songs")
        RankList(w.topTracks.take(5).map { Triple(it.track.name, it.track.artistLine, it.track.cover to it.track.id) }, round = false)
    }
    w.topArtists.firstOrNull()?.let { a ->
        s += Slide("artist", 0) {
            Kicker("Your top artist")
            Cover(a.image, a.trackId, 240.dp, CircleShape)
            Title(a.artist.name)
            Lead("${num(a.minutes)} minutes · ${a.plays} plays")
        }
    }
    if (w.topArtists.size > 1) s += Slide("artists", 1) {
        Kicker("Your top artists")
        RankList(w.topArtists.take(5).map { Triple(it.artist.name, "${num(it.minutes)} minutes", it.image to it.trackId) }, round = true)
    }
    s += Slide("personality", 2) {
        Kicker("Your listening personality")
        RIcon(RIcons.sparkle, 56.dp)
        Title(w.personality.name)
        Lead(w.personality.description)
        Small("You listened most around ${hourLabel(peakHour(w.hours))}" + if (w.longestStreak > 1) ", and played music ${w.longestStreak} days in a row." else ".")
    }
    s += Slide("summary", 3) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0x59000000)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("${w.year} WRAPPED", color = R.text, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Row {
                SummaryCol("Top artists", w.topArtists.take(5).map { it.artist.name }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                SummaryCol("Top songs", w.topTracks.take(5).map { it.track.name }, Modifier.weight(1f))
            }
            Row {
                Column(Modifier.weight(1f)) {
                    Text("Minutes listened", color = R.text.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text(num(w.minutes), color = R.text, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Personality", color = R.text.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text(w.personality.name, color = R.text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
    return s
}

@Composable
private fun SummaryCol(title: String, rows: List<String>, modifier: Modifier) {
    Column(modifier) {
        Text(title, color = R.text.copy(alpha = 0.8f), fontSize = 13.sp)
        rows.forEachIndexed { i, n -> Text("${i + 1}. $n", color = R.text, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

/** Full-screen story slides: tap right/left, auto-advance, progress bars on top (like Spotify's Wrapped). */
@Composable
private fun Stories(w: WrappedResponse, onClose: () -> Unit) {
    val slides = remember(w) { slidesFor(w) }
    val last = slides.lastIndex
    var i by rememberSaveable { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(i, paused) {
        if (paused || i == last) return@LaunchedEffect
        while (progress < 1f) {
            delay(50)
            progress += 50f / SLIDE_MS
        }
        progress = 0f
        i = (i + 1).coerceAtMost(last)
    }
    fun go(n: Int) {
        if (n > last) { onClose(); return }
        i = n.coerceIn(0, last)
        progress = 0f
    }
    val tone = TONES[slides[i].tone % TONES.size]
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(tone)).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            slides.forEachIndexed { n, _ ->
                val f = when { n < i -> 1f; n > i -> 0f; i == last -> 1f; else -> progress }
                Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x4DFFFFFF))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(f.coerceIn(0f, 1f)).background(R.text))
                }
            }
        }
        // Tap zones: left third goes back, the rest forward (the last slide closes).
        Row(Modifier.fillMaxSize().padding(top = 60.dp)) {
            Box(Modifier.weight(1f).fillMaxHeight().semantics { contentDescription = "Previous" }.clickable(indication = null, interactionSource = null) { go(i - 1) })
            Box(Modifier.weight(2f).fillMaxHeight().semantics { contentDescription = "Next" }.clickable(indication = null, interactionSource = null) { go(i + 1) })
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AnimatedContent(targetState = i, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "slide") { n ->
                Column(
                    Modifier.widthIn(max = 520.dp).padding(horizontal = 28.dp, vertical = 72.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) { slides[n].body() }
            }
        }
        Row(Modifier.align(Alignment.TopEnd).padding(top = 22.dp, end = 4.dp)) {
            IconButton(onClick = { paused = !paused }) { RIcon(if (paused) RIcons.play else RIcons.pause, 22.dp) }
            IconButton(onClick = onClose, modifier = Modifier.semantics { contentDescription = "Close" }) { RIcon(RIcons.close, 26.dp) }
        }
    }
}
