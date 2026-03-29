package com.xrbpowered.notemaster;

import java.util.HashSet;
import java.util.Set;

import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Synthesizer;

public class Midi {

	private static Synthesizer synth;
	private static MidiChannel channel;

	public static int volume = 64;

	private static Set<Integer> playingNotes = new HashSet<>();

	private Midi() {
	}

	public static void start() {
		try {
			synth = MidiSystem.getSynthesizer();
			synth.open();
			channel = synth.getChannels()[0];
		}
		catch(MidiUnavailableException e) {
			e.printStackTrace();
			System.exit(1);
		}
	}

	public static void noteOn(int note) {
		channel.noteOn(note, volume);
		playingNotes.add(note);
	}

	public static void noteOff(int note) {
		channel.noteOff(note);
		playingNotes.remove(note);
	}

	public static void off() {
		for(int note : playingNotes)
			channel.noteOff(note);
		playingNotes.clear();
	}

}
