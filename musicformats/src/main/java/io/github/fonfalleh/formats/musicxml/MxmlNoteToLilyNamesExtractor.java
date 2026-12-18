package io.github.fonfalleh.formats.musicxml;

import io.github.fonfalleh.formats.musicxml.model.MXML;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MxmlNoteToLilyNamesExtractor {

    public static List<String> extract(MXML mxml) {

        // TODO voices / systems

        // TODO parts

        List<List<Integer>> notes = new ArrayList<>();
        List<String> lilynotes = new ArrayList<>();
        for (int i = 0; i < mxml.parts.size(); i++) {
            StringBuilder sb = new StringBuilder();

            for (MXML.Measure measure : mxml.parts.get(i).measures) {
                sb.append("#").append(measure.number).append(" ");
                for (MXML.Note note : measure.notes) {
                    if (note.pitch == null) {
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

    public static String mxmlPitchToLilyNote(MXML.Pitch pitch) {
        StringBuilder sb = new StringBuilder();
        String name = pitch.step.toLowerCase(Locale.ROOT);
        sb.append(name);
        int alter = (int) pitch.alter;
        String alterString;
        if (alter >= 0) {
            sb.repeat("is", alter);
        } else {
            sb.repeat("es", -alter);
        }

        //TODO octave
        return sb.toString();
    }

}
