package com.astraj.launcher

import com.astraj.launcher.service.TopwayBtLogcatWatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TopwayParserTest {

    @Test
    fun testParseReturnId3ExactUserLog() {
        val log = "D/BTModel ( 1845): RETURN_ID3:musicTitle:TAMAM SENSİN musicAlbum:TAMAM SENSİN musicArtist:AYDEED"
        val result = TopwayBtLogcatWatcher.parseReturnId3(log)
        assertNotNull(result)
        assertEquals("TAMAM SENSİN", result?.first)
        assertEquals("AYDEED", result?.second)
    }

    @Test
    fun testParseReturnId3WithoutPrefix() {
        val log = "RETURN_ID3:musicTitle:Yalan musicAlbum:Albüm musicArtist:Duman"
        val result = TopwayBtLogcatWatcher.parseReturnId3(log)
        assertNotNull(result)
        assertEquals("Yalan", result?.first)
        assertEquals("Duman", result?.second)
    }

    @Test
    fun testParseReturnId3WithoutAlbum() {
        val log = "RETURN_ID3:musicTitle:Ah Canım Sevgilim musicArtist:Canozan"
        val result = TopwayBtLogcatWatcher.parseReturnId3(log)
        assertNotNull(result)
        assertEquals("Ah Canım Sevgilim", result?.first)
        assertEquals("Canozan", result?.second)
    }
}

