package com.xrbpowered.notemaster.musictheory;

public enum Accidental {
	NONE(0),
	NAT(0),
	SHARP(1),
	FLAT(-1),
	DBL_SHARP(2),
	DBL_FLAT(-2);

	public final int d;

	private Accidental(int d) {
		this.d = d;
	}

	public int applyOct(int octNote) {
		return (octNote + d + 12) % 12;
	}

}
