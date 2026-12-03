package io.github.revocx35.reddify.core

import kotlinx.serialization.Serializable

/*
 * Mirror of shared/api.d.ts (server repo). Unknown fields are ignored and every field has a default, so a newer
 * server never crashes this client. Keep in step with the server: change shared/api.d.ts first.
 */

@Serializable
data class ArtistRef(val id: String = "", val name: String = "")

@Serializable
data class AlbumRef(val id: String = "", val name: String = "")

@Serializable
data class Track(
    val id: String = "",
    val name: String = "",
    val artists: List<ArtistRef> = emptyList(),
    val album: AlbumRef? = null,
    val cover: String? = null,
    val durationMs: Long = 0,
    val explicit: Boolean = false,
    val playable: Boolean = true,
    val cached: Boolean? = null,
) {
    val artistLine: String get() = artists.joinToString(", ") { it.name }
}

@Serializable
data class Card(
    val kind: String = "",
    val id: String = "",
    val name: String = "",
    val subtitle: String = "",
    val image: String? = null,
    val track: Track? = null,
)

@Serializable
data class Section(val title: String = "", val items: List<Card> = emptyList())

@Serializable
data class HomeResponse(val greeting: String = "", val sections: List<Section> = emptyList(), val offline: Boolean = false)

@Serializable
data class SearchResponse(
    val query: String = "",
    val top: Card? = null,
    val tracks: List<Track> = emptyList(),
    val artists: List<Card> = emptyList(),
    val albums: List<Card> = emptyList(),
    val playlists: List<Card> = emptyList(),
    val offline: Boolean = false,
)

@Serializable
data class TrackPage(val tracks: List<Track> = emptyList(), val total: Int = 0, val offset: Int = 0)

@Serializable
data class AlbumInfo(
    val id: String = "",
    val name: String = "",
    val cover: String? = null,
    val artists: List<ArtistRef> = emptyList(),
    val year: String = "",
    val type: String = "album",
    val label: String = "",
)

@Serializable
data class AlbumResponse(val album: AlbumInfo = AlbumInfo(), val tracks: List<Track> = emptyList())

@Serializable
data class ArtistInfo(
    val id: String = "",
    val name: String = "",
    val image: String? = null,
    val header: String? = null,
    val monthlyListeners: Long? = null,
)

@Serializable
data class ArtistResponse(
    val artist: ArtistInfo = ArtistInfo(),
    val topTracks: List<Track> = emptyList(),
    val albums: List<Card> = emptyList(),
    val singles: List<Card> = emptyList(),
    val related: List<Card> = emptyList(),
)

@Serializable
data class PlaylistInfo(val id: String = "", val name: String = "", val description: String = "", val image: String? = null, val owner: String = "")

@Serializable
data class PlaylistResponse(val playlist: PlaylistInfo = PlaylistInfo(), val tracks: List<Track> = emptyList(), val total: Int = 0, val offset: Int = 0)

@Serializable
data class PrepareResponse(val id: String = "", val status: String = "none", val error: String? = null)

@Serializable
data class CastResponse(val url: String = "", val contentType: String = "audio/mp4", val cover: String? = null, val track: Track = Track())

@Serializable
data class LibraryResponse(
    val liked: Int = 0,
    val downloaded: Int = 0,
    /** The Spotify account's playlists, albums and artists (read-only), minus the ones removed in Reddify. */
    val playlists: List<Card> = emptyList(),
    /** Spotify items removed from Your Library in Reddify only (Spotify keeps them); can be restored. */
    val hidden: List<Card> = emptyList(),
    /** The user's own Reddify playlists (editable). */
    val mine: List<MyPlaylist> = emptyList(),
)

/** One cover of a Reddify playlist: Spotify CDN URL, with the library's cached cover as fallback. */
@Serializable
data class CoverRef(val url: String? = null, val trackId: String = "")

/** A playlist the user made in Reddify (stored on the server, private to its owner). */
@Serializable
data class MyPlaylist(
    val id: Long = 0,
    val name: String = "",
    val description: String = "",
    val count: Int = 0,
    val durationMs: Long = 0,
    val covers: List<CoverRef> = emptyList(),
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
)

@Serializable
data class MyPlaylistResponse(val playlist: MyPlaylist = MyPlaylist(), val tracks: List<Track> = emptyList())

@Serializable
data class AddTracksResponse(val added: Int = 0, val playlist: MyPlaylist = MyPlaylist())

/** POST /api/smart-shuffle: Spotify's recommendations to mix into a shuffled queue. */
@Serializable
data class SmartShuffleResponse(val tracks: List<Track> = emptyList(), val offline: Boolean = false)

/** GET /api/wrapped: the user's year in music, from what they played in Reddify (not Spotify's own Wrapped). */
@Serializable
data class WrappedResponse(
    val year: Int = 0,
    val years: List<Int> = emptyList(),
    val minutes: Long = 0,
    val plays: Int = 0,
    val songs: Int = 0,
    val artists: Int = 0,
    val topTracks: List<WrappedTrack> = emptyList(),
    val topArtists: List<WrappedArtist> = emptyList(),
    val topAlbums: List<WrappedAlbum> = emptyList(),
    /** Minutes per month (January first). */
    val months: List<Long> = emptyList(),
    /** Plays per hour of the day in the phone's time zone. */
    val hours: List<Int> = emptyList(),
    val topDay: WrappedDay? = null,
    val longestStreak: Int = 0,
    val firstTrack: Track? = null,
    val personality: WrappedPersonality = WrappedPersonality(),
)

@Serializable
data class WrappedTrack(val track: Track = Track(), val plays: Int = 0)

@Serializable
data class WrappedArtist(val artist: ArtistRef = ArtistRef(), val plays: Int = 0, val minutes: Long = 0, val image: String? = null, val trackId: String = "")

@Serializable
data class WrappedAlbum(val album: AlbumRef = AlbumRef(), val artist: String = "", val cover: String? = null, val trackId: String = "", val plays: Int = 0)

@Serializable
data class WrappedDay(val date: String = "", val minutes: Long = 0)

@Serializable
data class WrappedPersonality(val id: String = "all-rounder", val name: String = "", val description: String = "")

@Serializable
data class SpotifyStatus(
    val instance: Int = 0,
    val mode: String = "per-user",
    val canManage: Boolean = false,
    val browser: String = "stopped",
    val loggedIn: Boolean = false,
    val account: String? = null,
    val learned: List<String> = emptyList(),
)

@Serializable
data class Me(
    val id: Int = 0,
    val username: String = "",
    val displayName: String = "",
    val role: String = "user",
    val totp: Boolean = false,
    val local: Boolean = false,
    val oidc: Boolean = false,
    val csrf: String = "",
)

@Serializable
data class OidcInfo(val enabled: Boolean = false, val label: String = "authentik")

@Serializable
data class AuthState(val setupNeeded: Boolean = false, val localLogin: Boolean = true, val oidc: OidcInfo = OidcInfo(), val me: Me? = null)

@Serializable
data class LoginResponse(val token: String? = null, val me: Me = Me(), val mustChangePassword: Boolean = false)

@Serializable
data class ApiErrorBody(val error: String = "error", val message: String = "")
