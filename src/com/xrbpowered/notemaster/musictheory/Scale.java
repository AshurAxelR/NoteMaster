package com.xrbpowered.notemaster.musictheory;

public enum Scale {

	MAJOR("Ionian (Major)", 0, 2, 4, 5, 7, 9, 11),
	MINOR("Aeolian (Minor)", 0, 2, 3, 5, 7, 8, 10),
	DORIAN("Dorian", 0, 2, 3, 5, 7, 8, 11),
	MIXOLYDIAN("Mixolydian", 0, 2, 4, 5, 7, 8, 11),
	LYDIAN("Lydian", 0, 2, 4, 6, 7, 9, 11),
	PHRYGIAN("Phrygian", 0, 1, 3, 5, 7, 8, 10),
	LOCRIAN("Locrian", 0, 1, 3, 5, 6, 8, 10);

	public final String name;
	public final int[] scale;

	private Scale(String name, int... scale) {
		this.name = name;
		this.scale = scale;
	}

	public int getAug(int i) {
		return scale[i] - MAJOR.scale[i];
	}

}
