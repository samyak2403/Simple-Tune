package com.zionhuang.innertube

import com.zionhuang.innertube.models.response.BrowseResponse
import com.zionhuang.innertube.pages.PlaylistPage
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistParsingTest {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    @Test
    fun `parses auto-made playlist items without playlistSetVideoId`() {
        val payload = """
            {
              "responseContext": {},
              "contents": {
                "twoColumnBrowseResultsRenderer": {
                  "tabs": [{
                    "tabRenderer": {
                      "content": {
                        "sectionListRenderer": {
                          "contents": [{
                            "musicResponsiveHeaderRenderer": {
                              "title": { "runs": [{ "text": "Liked music" }] }
                            }
                          }]
                        }
                      }
                    }
                  }],
                  "secondaryContents": {
                    "sectionListRenderer": {
                      "contents": [{
                        "musicPlaylistShelfRenderer": {
                          "playlistId": "LM",
                          "contents": [{
                            "musicResponsiveListItemRenderer": {
                              "flexColumns": [{
                                "musicResponsiveListItemFlexColumnRenderer": {
                                  "text": { "runs": [{ "text": "Song Title" }] }
                                }
                              }],
                              "thumbnail": {
                                "musicThumbnailRenderer": {
                                  "thumbnail": {
                                    "thumbnails": [{ "url": "https://lh3.googleusercontent.com/test=w544-h544", "width": 544, "height": 544 }]
                                  }
                                }
                              },
                              "playlistItemData": {
                                "videoId": "abc123"
                              }
                            }
                          }]
                        }
                      }]
                    }
                  }
                }
              }
            }
        """.trimIndent()

        val response = json.decodeFromString<BrowseResponse>(payload)
        val shelf = response.contents
            ?.twoColumnBrowseResultsRenderer
            ?.secondaryContents
            ?.sectionListRenderer
            ?.contents
            ?.firstNotNullOfOrNull { it.musicPlaylistShelfRenderer }
        assertNotNull(shelf)
        val songs = shelf!!.contents.mapNotNull(PlaylistPage::fromShelfContent)
        assertEquals(1, songs.size)
        assertEquals("abc123", songs[0].id)
        assertEquals("Song Title", songs[0].title)
        assertNull(songs[0].setVideoId)
    }

    @Test
    fun `parses podcast episodes rendered with musicMultiRowListItemRenderer`() {
        val payload = """
            {
              "responseContext": {},
              "contents": {
                "twoColumnBrowseResultsRenderer": {
                  "secondaryContents": {
                    "sectionListRenderer": {
                      "contents": [{
                        "musicShelfRenderer": {
                          "contents": [{
                            "musicMultiRowListItemRenderer": {
                              "title": { "runs": [{ "text": "Episode 1" }] },
                              "secondTitle": { "runs": [{ "text": "Podcast Show" }] },
                              "subtitle": { "runs": [{ "text": "12:34" }] },
                              "onTap": {
                                "watchEndpoint": { "videoId": "ep123" }
                              },
                              "thumbnail": {
                                "musicThumbnailRenderer": {
                                  "thumbnail": {
                                    "thumbnails": [{ "url": "https://lh3.googleusercontent.com/ep=w544-h544", "width": 544, "height": 544 }]
                                  }
                                }
                              }
                            }
                          }]
                        }
                      }]
                    }
                  }
                }
              }
            }
        """.trimIndent()

        val response = json.decodeFromString<BrowseResponse>(payload)
        val shelf = response.contents
            ?.twoColumnBrowseResultsRenderer
            ?.secondaryContents
            ?.sectionListRenderer
            ?.contents
            ?.firstNotNullOfOrNull { it.musicShelfRenderer }
        assertNotNull(shelf)
        val items = shelf!!.contents.orEmpty().mapNotNull(PlaylistPage::fromShelfContent)
        assertEquals(1, items.size)
        assertEquals("ep123", items[0].id)
        assertEquals("Episode 1", items[0].title)
        assertEquals("Podcast Show", items[0].artists.first().name)
        assertEquals(754, items[0].duration)
    }
}
