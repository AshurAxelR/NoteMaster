package com.xrbpowered.notemaster.musictheory;

import static com.xrbpowered.notemaster.musictheory.Accidental.*;

public class Staff {

	public static class StaffNote {
		public int note;
		public Staff staffBefore;
		public Staff staffAfter;
		public int staffLine;
		public int octLine;
		public Accidental acc;
	}

	private static final int[] lineNotes = {11, 0, 2, 4, 5, 7, 9, 0};
	private static final Accidental[] amendingAccidentals = {NAT, SHARP, FLAT, DBL_SHARP, DBL_FLAT};

	public final Clef clef;
	public final KeySignature key;

	private final Accidental[] lineAcc;

	public Staff(Clef clef, KeySignature key) {
		this.clef = clef;
		this.key = key;
		this.lineAcc = key.getLineAccidentals();
	}

	public Staff(Staff prev) {
		this.clef = prev.clef;
		this.key = prev.key;
		this.lineAcc = prev.lineAcc.clone();
	}

	private Accidental calcAccidental(int octLine, int octNote) {
		Accidental prev = lineAcc[octLine];
		if(prev.applyOct(lineNotes[octLine]) == octNote)
			return NONE;
		else {
			for(Accidental acc : amendingAccidentals) {
				if(acc.applyOct(lineNotes[octLine]) == octNote)
					return acc;
			}
			throw new UnsupportedOperationException(
					String.format("Cannot find accidental for %d", octNote - lineNotes[octLine]));
		}
	}

	private int calcStaffLine(int oct, int octLine) {
		if(octLine == 0)
			octLine = 7;
		if(clef == Clef.TREBLE)
			return octLine + (oct - 6) * 7;
		else
			return octLine + (oct - 4) * 7 - 2;
	}

	public StaffNote getNote(int note, int aug) {
		StaffNote sn = new StaffNote();
		sn.note = note + aug;

		int octNote = note % 12;
		sn.octLine = key.findOctLine(octNote);
		sn.acc = calcAccidental(sn.octLine, (octNote + aug + 12) % 12);

		int oct = note / 12;
		// account for B# and Cb
		if(octNote == 0 && sn.octLine == 0)
			oct--;
		else if(octNote == 11 && sn.octLine == 1)
			oct++;
		sn.staffLine = calcStaffLine(oct, sn.octLine);

		sn.staffBefore = this;
		sn.staffAfter = new Staff(this);
		if(sn.acc != NONE)
			sn.staffAfter.lineAcc[sn.octLine] = sn.acc;

		return sn;
	}

}
