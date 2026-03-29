package com.xrbpowered.notemaster.musictheory;

import static com.xrbpowered.notemaster.musictheory.Accidental.*;

public enum KeySignature {

	C(0, SHARP, 0),
	G(7, SHARP, 1),
	F(5, FLAT, 1),
	D(2, SHARP, 2),
	B_FLAT(10, FLAT, 2),
	A(9, SHARP, 3),
	E_FLAT(3, FLAT, 3),
	E(4, SHARP, 4),
	A_FLAT(8, FLAT, 4),
	B(11, SHARP, 5),
	D_FLAT(1, FLAT, 5),
	F_SHARP(6, SHARP, 6),
	G_FLAT(6, FLAT, 6),
	C_SHARP(1, SHARP, 7),
	C_FLAT(11, FLAT, 7);

	public final int note;
	public final Accidental acc;
	public final int num;

	// lazy-calculated in calcTables() because enum constructor cannot access static fields
	private Accidental[] lineAcc = null;
	private int[] octLineTable = null;

	private KeySignature(int note, Accidental acc, int num) {
		this.note = note;
		this.acc = acc;
		this.num = num;
	}

	private void calcTables() {
		lineAcc = new Accidental[7];
		for(int i = 0; i < 7; i++) {
			int line = (acc == SHARP) ? sharpPositions[i] : flatPositions[i];
			line = (line + 7) % 7;
			lineAcc[line] = (i < num) ? acc : NONE;
		}

		octLineTable = ((acc == SHARP) ? sharpOctLineTable : flatOctLineTable).clone();
		// amend for E#, B#, Fb and Cb
		if(num >= 6) {
			if(acc == SHARP)
				octLineTable[5]--;
			else
				octLineTable[11]++;
		}
		if(num >= 7) {
			if(acc == SHARP)
				octLineTable[0]--;
			else
				octLineTable[4]++;
		}
	}

	public Accidental[] getLineAccidentals() {
		if(lineAcc == null)
			calcTables();
		return lineAcc.clone();
	}

	public int findOctLine(int octNote) {
		if(octLineTable == null)
			calcTables();
		return octLineTable[octNote];
	}

	public static final int[] sharpPositions = {4, 1, 5, 2, -1, 3, 0};
	public static final int[] flatPositions = {0, 3, -1, 2, -2, 1, -3};

	private static final int[] sharpOctLineTable = {1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6, 0};
	private static final int[] flatOctLineTable = {1, 2, 2, 3, 3, 4, 5, 5, 6, 6, 0, 0};

}
