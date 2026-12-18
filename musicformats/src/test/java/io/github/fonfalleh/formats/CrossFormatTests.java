package io.github.fonfalleh.formats;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.github.fonfalleh.formats.midi.MidiNoteExtractor;
import io.github.fonfalleh.formats.musicxml.MxmlNoteToLilyNamesExtractor;
import io.github.fonfalleh.formats.musicxml.model.MXML;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import javax.sound.midi.InvalidMidiDataException;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.List;

public class CrossFormatTests {
    //TODO take song on multiple formats, compare extracted results between different extractions, and through chained calls


    @Test
    void xmlToLilyToMidi_vs_midiExtract() throws IOException, URISyntaxException, InvalidMidiDataException {
        XmlMapper xmlMapper = new XmlMapper();
        MXML mxml = xmlMapper.readValue(this.getClass().getResourceAsStream("/musescore_musicxml/juljul_nordqvist.musicxml"), MXML.class);

        //TODO prettify interfaces...
        List<String> extract = MxmlNoteToLilyNamesExtractor.extract(mxml);
        String lily = String.join(" ", Arrays.stream(extract.getFirst().split(" ")).sequential()
                .filter(s -> !s.startsWith("#"))
                .map(n -> String.valueOf(LilyToMidi.lilyPitchToMidiPitch(n)))
                .toList()
        );

        File file = new File(this.getClass().getResource("/musescore_midi/juljul_nordqvist.mid").toURI());

        List<Integer> lists = MidiNoteExtractor.extractPitchTracksFromFile(file).getFirst();
        String join = String.join(" ", lists.stream().map(String::valueOf).toList());

        Assertions.assertEquals(join, lily);
        //TODO make less repulsive
    }
}
