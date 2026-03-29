package com.xrbpowered.notemaster.ui;

import static com.xrbpowered.zoomui.GraphAssist.CENTER;
import static com.xrbpowered.zoomui.MouseInfo.LEFT;

import java.awt.Color;
import java.awt.event.KeyEvent;

import com.xrbpowered.notemaster.Midi;
import com.xrbpowered.notemaster.musictheory.Scale;
import com.xrbpowered.zoomui.GraphAssist;
import com.xrbpowered.zoomui.MouseInfo;
import com.xrbpowered.zoomui.UIContainer;
import com.xrbpowered.zoomui.UIElement;
import com.xrbpowered.zoomui.std.UIButton;

public class UIPianoKeys extends UIContainer {

	private static final int numOctaves = 7;
	private static final int startOctave = 2;

	private static final boolean[] hasBlack = {true, true, false, true, true, true, false};

	private static final int[] octHotkeyCodes = {
		KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4,
		KeyEvent.VK_5, KeyEvent.VK_6, KeyEvent.VK_7
	};
	private static final int[] hotkeyCodes = {
		KeyEvent.VK_Z, KeyEvent.VK_S, KeyEvent.VK_X, KeyEvent.VK_D,
		KeyEvent.VK_C, KeyEvent.VK_V, KeyEvent.VK_G, KeyEvent.VK_B,
		KeyEvent.VK_H, KeyEvent.VK_N, KeyEvent.VK_J, KeyEvent.VK_M
	};

	private static final float margin = 48;
	private static final float hotkeyBoxSize = 28;

	private static final float whiteKeyWidth = 32;
	private static final float whiteKeyHeight = 140;
	private static final float blackKeyWidth = 16;
	private static final float blackKeyHeight = 90;

	private static final Color backgroundColor = new Color(0xeaeaea);
	private static final Color hotkeyBoxBgColor = new Color(0x777777);
	private static final Color hotkeyBoxFgColor = Color.WHITE;

	private static final Color whiteColor = Color.WHITE;
	private static final Color whiteDownColor = new Color(0xeeeeee);
	private static final Color blackColor = Color.BLACK;
	private static final Color blackDownColor = new Color(0x444444);
	private static final Color borderColor = new Color(0x777777);

	public abstract class PianoKey extends UIElement {
		public final int oct;
		public final int octNote;
		public final int note;
		protected boolean down;

		public PianoKey(int oct, int octNote) {
			super(UIPianoKeys.this);
			this.oct = oct;
			this.octNote = octNote;
			this.note = (oct + startOctave) * 12 + octNote;
			keys[oct * 12 + octNote] = this;
		}

		public void keyOn() {
			down = true;
			Midi.noteOn(note);
			repaint();
		}

		public void keyOff() {
			down = false;
			Midi.noteOff(note);
			repaint();
		}

		@Override
		public void onMouseReleased() {
			keyOff();
		}

		@Override
		public boolean onMouseDown(float x, float y, MouseInfo mouse) {
			if(mouse.eventButton == LEFT) {
				keyOn();
				return true;
			}
			else
				return false;
		}

		@Override
		public boolean onMouseUp(float x, float y, MouseInfo mouse, UIElement initiator) {
			if(mouse.eventButton == LEFT) {
				keyOff();
				return true;
			}
			else
				return false;
		}
	}

	public class WhiteKey extends PianoKey {
		public WhiteKey(int oct, int k) {
			super(oct, Scale.MAJOR.scale[k]);
			setSize(whiteKeyWidth, whiteKeyHeight);
		}

		@Override
		public void paint(GraphAssist g) {
			float x = getWidth() / 2;
			float h = getHeight();
			g.resetStroke();
			g.fill(this, down ? whiteDownColor : whiteColor);
			g.border(this, borderColor);
			if(note == 60)
				g.fillRect(x - 2, h - 6, 4, 4);

			// hotkey
			if(oct == activeOct)
				paintHotkey(g, x, h + margin / 2, hotkeyCodes[octNote]);
			else if(octNote == 0) {
				float y = h + margin / 2;
				g.line(x, y, x + whiteKeyWidth * 6, y);
				g.line(x, y - 4, x, y + 4);
				g.line(x + whiteKeyWidth * 6, y - 4, x + whiteKeyWidth * 6, y + 4);
				paintHotkey(g, x + whiteKeyWidth * 3, y, octHotkeyCodes[oct]);
			}
		}
	}

	public class BlackKey extends PianoKey {
		public BlackKey(int oct, int k) {
			super(oct, Scale.MAJOR.scale[k] + 1);
			setSize(blackKeyWidth, blackKeyHeight);
		}

		@Override
		public void paint(GraphAssist g) {
			g.resetStroke();
			g.fill(this, down ? blackDownColor : blackColor);
			g.border(this, borderColor);

			// hotkey
			if(oct == activeOct)
				paintHotkey(g, getWidth() / 2, -margin / 2, hotkeyCodes[octNote]);
		}
	}

	private int activeOct = 5 - startOctave;
	private PianoKey[] keys = new PianoKey[numOctaves * 12];

	public UIPianoKeys(UIContainer parent) {
		super(parent);
		setSize(whiteKeyWidth * numOctaves * 7, whiteKeyHeight + margin * 2);

		int x = 0;
		for(int oct = 0; oct < numOctaves; oct++) {
			for(int k = 0; k < 7; k++) {
				PianoKey key = new WhiteKey(oct, k);
				key.setPosition(x * whiteKeyWidth, margin);
				x++;
			}
		}
		x = 0;
		for(int oct = 0; oct < numOctaves; oct++) {
			for(int k = 0; k < 7; k++) {
				if(hasBlack[k]) {
					PianoKey key = new BlackKey(oct, k);
					key.setPosition(x * whiteKeyWidth + whiteKeyWidth - blackKeyWidth / 2, margin);
				}
				x++;
			}
		}
	}

	@Override
	protected void paintBackground(GraphAssist g) {
		g.fill(this, backgroundColor);
	}

	public void onKeyEvent(boolean pressed, int keyCode) {
		for(int octNote = 0; octNote < 12; octNote++) {
			if(keyCode == hotkeyCodes[octNote]) {
				PianoKey key = keys[activeOct * 12 + octNote];
				if(pressed) {
					if(!key.down)
						key.keyOn();
				}
				else
					key.keyOff();
				return;
			}
		}
		for(int oct = 0; oct < numOctaves; oct++) {
			if(keyCode == octHotkeyCodes[oct]) {
				for(PianoKey key : keys) {
					if(key.down)
						key.keyOff();
				}
				activeOct = oct;
				repaint();
				return;
			}
		}
	}

	private static void paintHotkey(GraphAssist g, float x, float y, int keyCode) {
		g.fillRect(x - hotkeyBoxSize / 2, y - hotkeyBoxSize / 2, hotkeyBoxSize, hotkeyBoxSize, hotkeyBoxBgColor);
		g.drawRect(x - hotkeyBoxSize / 2, y - hotkeyBoxSize / 2, hotkeyBoxSize, hotkeyBoxSize, hotkeyBoxFgColor);
		g.setFont(UIButton.font); // FIXME built-in font
		g.drawString(KeyEvent.getKeyText(keyCode), x, y, CENTER, CENTER);
	}

}
