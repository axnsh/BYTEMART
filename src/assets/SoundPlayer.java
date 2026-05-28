package assets;

import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class SoundPlayer {
   
   public static void playSound(String fileName) {
      try {
         // This searches for the file dynamically inside the 'assets' package/folder
         URL soundURL = SoundPlayer.class.getResource(fileName);
         
         if (soundURL != null) {
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(soundURL);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInput);
            clip.start();
         } else {
            System.out.println("Audio file not found in classpath: " + fileName);
         }
      } catch (Exception e) {
         System.out.println("Error playing sound: " + e.getMessage());
      }
   }
}