package com.xrbpowered.notemaster;

import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import com.xrbpowered.notemaster.ui.UIPianoKeys;
import com.xrbpowered.notemaster.ui.UIStaff;
import com.xrbpowered.zoomui.GraphAssist;
import com.xrbpowered.zoomui.UIContainer;
import com.xrbpowered.zoomui.swing.SwingFrame;
import com.xrbpowered.zoomui.swing.SwingWindowFactory;

public class NoteMaster extends UIContainer {

	private static final Color backgroundColor = new Color(0xf5f5f5);

	public final UIStaff staff;
	public final UIPianoKeys keyboard;

	public NoteMaster(UIContainer parent) {
		super(parent);
		staff = new UIStaff(this);
		keyboard = new UIPianoKeys(this);
	}

	@Override
	public void layout() {
		float h = staff.getHeight() + keyboard.getHeight();
		float y = getHeight() / 2 - h / 2;
		staff.setPosition(getWidth() / 2 - staff.getWidth() / 2, y);
		staff.margin = (keyboard.getWidth() - staff.getWidth()) / 2;
		y += staff.getHeight();
		keyboard.setPosition(getWidth() / 2 - keyboard.getWidth() / 2, y);
		super.layout();
	}

	@Override
	protected void paintBackground(GraphAssist g) {
		g.fill(this, backgroundColor);
	}

	public static void main(String[] args) {
		Midi.start();

		SwingFrame frame = new SwingFrame(SwingWindowFactory.use(), "MidiTrain", 1600, 600, true, false) {
			@Override
			public void onClose() {
				Midi.off();
				System.exit(0);
			}
		};

		NoteMaster root = new NoteMaster(frame.getContainer());

		frame.panel.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				root.keyboard.onKeyEvent(true, e.getKeyCode());
			}

			@Override
			public void keyReleased(KeyEvent e) {
				root.keyboard.onKeyEvent(false, e.getKeyCode());
			}
		});

		frame.show();
	}

}
