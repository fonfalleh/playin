package io.github.fonfalleh.formats.musicxml;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.github.fonfalleh.formats.musicxml.model.MXML;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MxmlNoteToLilyNamesExtractorTest {

    @Test
    void foo() throws IOException {
        XmlMapper xmlMapper = new XmlMapper();
        MXML mxml = xmlMapper.readValue(this.getClass().getResourceAsStream("/musescore_musicxml/juljul_nordqvist.musicxml"), MXML.class);

        List<String> extract = MxmlNoteToLilyNamesExtractor.extract(mxml);

        //TODO asserts. Or maybe approvaltests?
    }

    // TODO joined tests. Pipe into lilypond translation
    //TODO dots, octaves, durations? split voices
}
