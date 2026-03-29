package com.xrbpowered.notemaster.ui;

import java.awt.Shape;

import com.xrbpowered.notemaster.musictheory.Accidental;
import com.xrbpowered.notemaster.musictheory.Clef;
import com.xrbpowered.zoomui.GraphAssist;
import com.xrbpowered.zoomui.icons.SvgFile;

public class MusicShape {

	private static final String svgPath = "svg";
	private static final String pathId = "shape";
	private static final double svgScale = 100.0;

	public static final MusicShape trebleClef = new MusicShape("treble_clef");
	public static final MusicShape bassClef = new MusicShape("bass_clef");
	public static final MusicShape note = new MusicShape("note");
	public static final MusicShape[] accidentals = {
		null,
		new MusicShape("nat"),
		new MusicShape("sharp"),
		new MusicShape("flat"),
		new MusicShape("double_sharp"),
		new MusicShape("double_flat")
	};

	private final String source;
	private Shape shape = null;

	public MusicShape(String source) {
		this.source = String.format("%s/%s.svg", svgPath, source);
	}

	public Shape getShape() {
		if(shape == null)
			shape = new SvgFile(source).getPath(pathId, svgScale);
		return shape;
	}

	public void paint(GraphAssist g) {
		g.graph.fill(getShape());
	}

	public static void paintClef(GraphAssist g, Clef clef) {
		(clef == Clef.TREBLE ? trebleClef : bassClef).paint(g);
	}

	public static void paintAccidental(GraphAssist g, Accidental acc) {
		MusicShape shape = accidentals[acc.ordinal()];
		if(shape != null)
			shape.paint(g);
	}

}
