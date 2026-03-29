package com.xrbpowered.notemaster.ui;

import static java.awt.BasicStroke.CAP_ROUND;
import static java.awt.BasicStroke.JOIN_MITER;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;

import com.xrbpowered.notemaster.musictheory.Accidental;
import com.xrbpowered.notemaster.musictheory.Clef;
import com.xrbpowered.notemaster.musictheory.KeySignature;
import com.xrbpowered.notemaster.musictheory.Scale;
import com.xrbpowered.notemaster.musictheory.Staff;
import com.xrbpowered.notemaster.musictheory.Staff.StaffNote;
import com.xrbpowered.zoomui.GraphAssist;
import com.xrbpowered.zoomui.UIContainer;
import com.xrbpowered.zoomui.UIElement;

public class UIStaff extends UIElement {

	public static final int notesPerBar = 4;
	public static final int numBars = 2;
	public static final int numNotes = numBars * notesPerBar;

	private static final float lineSpacing = 176.3889f;
	private static final float lineStrokeW = 14.1111f;
	private static final float barStrokeW = lineStrokeW * 2;

	private static final float stemXOffs = 104.59523f;
	private static final float stemYOffs = 33.0729f;
	private static final float stemSize = lineSpacing * 3.5f;
	private static final float stemSizeB = lineSpacing * 3f;
	private static final float stemStrokeW = 22.9306f;
	private static final float ledgerLineHWidth = 169.0164f;
	private static final float ledgerStrokeW = lineStrokeW * 2;
	private static final float accidentalXOffs = -252.12611f;

	private static final float clefWidth = 640f;
	private static final float keySignDist = 200f;
	private static final float keySignWidth = keySignDist * 8;

	private static final float noteSpacing = 1095f;
	private static final float staffWidth = clefWidth + keySignWidth + noteSpacing * 8;
	private static final float staffHeight = lineSpacing * 16;

	private static final float scale = 16f / lineSpacing;

	private static final Color staffColor = new Color(0xf5f0ea);
	private static final Stroke stemStroke = new BasicStroke(stemStrokeW, CAP_ROUND, JOIN_MITER);

	private Staff staff;
	private StaffNote[] staffNotes = new StaffNote[numNotes];

	public float margin = 0f;

	public UIStaff(
			UIContainer parent) {
		super(parent);
		setSize(staffWidth * scale, staffHeight * scale);

		// temporary until the game feature is implemented
		generateScale(Clef.TREBLE, KeySignature.D, 5, Scale.MINOR);
	}

	public void generateScale(Clef clef, KeySignature key, int oct, Scale scale) {
		int root = oct * 12 + key.note;
		int[] notes = new int[8];
		int[] aug = new int[8];
		for(int i = 0; i < 7; i++) {
			notes[i] = root + Scale.MAJOR.scale[i];
			aug[i] = scale.getAug(i);
		}
		notes[7] = root + 12;
		aug[7] = 0;
		setNotes(clef, key, notes, aug);
	}

	public void setNotes(Clef clef, KeySignature key, int[] notes, int[] aug) {
		if(notes.length != numNotes)
			throw new IllegalArgumentException();
		staff = new Staff(clef, key);
		int n = 0;
		for(int b = 0; b < numBars; b++) {
			Staff s = staff;
			for(int i = 0; i < notesPerBar; i++) {
				StaffNote note = s.getNote(notes[n], aug[n]);
				s = note.staffAfter;
				staffNotes[n] = note;
				n++;
			}
		}
	}

	private static void paintKeySignature(GraphAssist g, KeySignature key, boolean bass) {
		g.pushTx();
		int num = key.num;
		int[] lines = (key.acc == Accidental.SHARP) ? KeySignature.sharpPositions : KeySignature.flatPositions;
		MusicShape shape = MusicShape.accidentals[key.acc.ordinal()];

		g.translate(-num * keySignDist / 2, 0);
		for(int i = 0; i < num; i++) {
			g.pushTx();
			int line = lines[i];
			if(bass)
				line -= 2;
			g.translate(0, -line * lineSpacing / 2);
			shape.paint(g);
			g.popTx();
			g.translate(keySignDist, 0);
		}
		g.popTx();
	}

	private static void paintNote(GraphAssist g, int line, Accidental acc) {
		g.pushTx();
		int d = (line >= 0) ? 1 : -1;
		if(line < -5 || line > 5) {
			// ledger lines
			g.setStroke(ledgerStrokeW);
			for(int p = 6 * d; Math.abs(p) <= Math.abs(line); p += d * 2) {
				float y = -p * lineSpacing / 2;
				g.line(-ledgerLineHWidth, y, ledgerLineHWidth, y);
			}
		}

		// note
		g.translate(0, -line * lineSpacing / 2);
		MusicShape.note.paint(g);

		// accidental
		if(acc != Accidental.NONE) {
			g.pushTx();
			g.translate(accidentalXOffs, 0);
			MusicShape.paintAccidental(g, acc);
			g.popTx();
		}

		// stem
		float stem = (line == 0) ? stemSizeB : stemSize;
		g.graph.setStroke(stemStroke);
		g.line(-d * stemXOffs, d * stemYOffs, -d * stemXOffs, d * stem);
		g.popTx();
	}

	@Override
	public void paint(GraphAssist g) {
		g.fillRect(-margin, 0, getWidth() + margin * 2f, getHeight(), staffColor);
		g.translate(0, getHeight() / 2);
		g.scale(scale);
		g.setColor(Color.BLACK);

		// staff
		g.setStroke(lineStrokeW);
		for(int i = -2; i <= 2; i++) {
			float y = i * lineSpacing;
			g.line(0, y, getWidth() / scale, y);
		}

		// clef
		MusicShape.paintClef(g, staff.clef);
		g.setStroke(barStrokeW);
		g.line(0, -lineSpacing * 2, 0, lineSpacing * 2);

		g.translate(clefWidth + keySignWidth / 2, 0);
		paintKeySignature(g, staff.key, staff.clef == Clef.BASS);
		g.translate(keySignWidth / 2, 0);

		// notes
		int n = 0;
		for(int b = 0; b < numBars; b++) {
			g.translate(noteSpacing / 2f, 0);
			for(int i = 0; i < notesPerBar; i++) {
				StaffNote note = staffNotes[n];
				paintNote(g, note.staffLine, note.acc);
				n++;

				if(i < notesPerBar - 1)
					g.translate(noteSpacing, 0);
				else {
					g.translate(noteSpacing / 2f, 0);
					g.setStroke(barStrokeW);
					g.line(0, -lineSpacing * 2, 0, lineSpacing * 2);
				}
			}
		}
	}

}
