package io.github.fonfalleh.formats.musicxml;

import io.github.fonfalleh.formats.musicxml.model.MXML;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class MxmlNoteToLilyNamesExtractor {

    public static List<String> extract(MXML mxml) {

        // TODO voices / systems

        // TODO parts

        List<String> lilynotes = new ArrayList<>();
        for (int i = 0; i < mxml.parts.size(); i++) {
            StringBuilder sb = new StringBuilder();

            for (MXML.Measure measure : mxml.parts.get(i).measures) {
                sb.append("#").append(measure.number).append(" ");
                for (MXML.Note note : measure.notes) {
                    if (note.pitch == null || note.voice != 1) { // TODO voice splits, e.g. last note in B2 in juljul. One instance per voice? Find out more about representation in mxml.
                        continue;
                    }
                    String lily = mxmlPitchToLilyNote(note.pitch);
                    sb.append(lily).append(" ");
                }
            }
            lilynotes.add(sb.toString());
        }

        return lilynotes;
    }

    //TODO verify if stringbuilder is slow?
    // https://www.baeldung.com/java-string-performance Hmm... benchmarking! Can be nice
    public static String mxmlPitchToLilyNote(MXML.Pitch pitch) {
        StringBuilder sb = new StringBuilder();
        String name = pitch.step.toLowerCase(Locale.ROOT);
        sb.append(name);
        int alter = (int) pitch.alter;
        if (alter >= 0) {
            sb.repeat("is", alter);
        } else {
            sb.repeat("es", -alter);
        }

        //XML: octave 4: starts with middle c
        // lily: c' is middle c
        // i.e. octave 3 : c

        if (pitch.octave >= 3) {
            sb.repeat("'", pitch.octave - 3);
            //NOOP
        } else {
            sb.repeat(",", 3 - pitch.octave);
        }
        return sb.toString();
    }

}
