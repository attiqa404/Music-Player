package com.mycompany.musicplayer;

import static com.mycompany.musicplayer.Theme.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.io.Serializable;

// ===================== PLAYLIST CLASSES (MODULE #2 ) =====================

//songs playlist name
class SongForPlaylist implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title, artist;
    private int duration;

    public SongForPlaylist(String title, String artist, int duration) {
        this.title = title; this.artist = artist; this.duration = duration;
    }
    public String getTitle()  { return title; }
    public String getArtist() { return artist; }
    public int getDuration()  { return duration; }
    public String getFormattedDuration() {
        return String.format("%d:%02d", duration / 60, duration % 60);
    }
}

class UserPlaylist implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name, ownerEmail;
    private ArrayList<SongForPlaylist> songs;

    public UserPlaylist(String name, String ownerEmail) {
        this.name = name; this.ownerEmail = ownerEmail;
        this.songs = new ArrayList<>();
    }
    public String getName()       { return name; }
    public String getOwnerEmail() { return ownerEmail; }
    public ArrayList<SongForPlaylist> getSongs() { return songs; }
    public void addSong(SongForPlaylist s) { songs.add(s); }
    public void removeSong(int i) { if (i >= 0 && i < songs.size()) songs.remove(i); }

    public String getTotalDuration() {
        int t = 0; for (SongForPlaylist s : songs) t += s.getDuration();
        return String.format("%d:%02d", t / 60, t % 60);
    }
}

// ===================== PLAYLIST FILE MANAGER =====================
class PlaylistFileManager {
    private static final String PLAYLIST_DIR = "user_playlists";
    static { new File(PLAYLIST_DIR).mkdirs(); }

   //save in disk or memory
    public static void savePlaylists(String userEmail, ArrayList<UserPlaylist> playlists) {
        File f = new File(PLAYLIST_DIR + "/" + sanitize(userEmail) + "_playlists.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
            oos.writeObject(playlists);
        } catch (IOException e) {
            System.err.println("Error saving playlists: " + e.getMessage());
        }
    }

   //now load from disk or take from memory if exist
    @SuppressWarnings("unchecked")
    public static ArrayList<UserPlaylist> loadPlaylists(String userEmail) {
        File f = new File(PLAYLIST_DIR + "/" + sanitize(userEmail) + "_playlists.dat");
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (ArrayList<UserPlaylist>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading playlists: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //load every playlist that found in users.txt
    public static ArrayList<UserPlaylist> loadAllPlaylists() {
        ArrayList<UserPlaylist> all = new ArrayList<>();
        File usersFile = new File("users.txt");
        if (!usersFile.exists()) return all;
        try (BufferedReader br = new BufferedReader(new FileReader(usersFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    all.addAll(loadPlaylists(parts[1].trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading users for admin: " + e.getMessage());
        }
        return all;
    }

    public static void deletePlaylistFile(String userEmail) {
        File f = new File(PLAYLIST_DIR + "/" + sanitize(userEmail) + "_playlists.dat");
        if (f.exists()) f.delete();
    }

    private static String sanitize(String email) {
        return email.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
}

// ===================== SONG CLASS  (MODULE #1 )=====================
class Song implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title, artist, album, duration;
    private float freq;

    public Song(String title, String artist, String album, String duration, float freq) {
        this.title = title; this.artist = artist; this.album = album;
        this.duration = duration; this.freq = freq;
    }
    public String getTitle()    { return title; }
    public String getArtist()   { return artist; }
    public String getAlbum()    { return album; }
    public String getDuration() { return duration; }
    public float  getFreq()     { return freq; }
    public void setTitle(String v)    { title = v; }
    public void setArtist(String v)   { artist = v; }
    public void setAlbum(String v)    { album = v; }
    public void setDuration(String v) { duration = v; }
    public void setFreq(float v)      { freq = v; }

    public int getTotalSeconds() {
        try { String[] p = duration.split(":"); return Integer.parseInt(p[0])*60+Integer.parseInt(p[1]); }
        catch (Exception e) { return 180; }
    }
    public String toCSV() { return title+"|"+artist+"|"+album+"|"+duration+"|"+freq; }
    public static Song fromCSV(String line) {
        String[] p = line.split("\\|", -1); if (p.length < 4) return null;
        float fr = 440f;
        if (p.length >= 5) { try { fr = Float.parseFloat(p[4].trim()); } catch (Exception ignored) {} }
        return new Song(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), fr);
    }
    @Override public String toString() { return title+" - "+artist+" ["+duration+"]"; }
}

// ===================== MUSIC LIBRARY =====================
class MusicLibrary {
    private final ArrayList<Song> songs = new ArrayList<>();
    private static final String FILE = "songs.txt";

    private static final Object[][] DEFAULTS = {
        {"Blinding Lights",  "The Weeknd",    "After Hours",      "3:20", 523.25f},
        {"Shape of You",     "Ed Sheeran",    "Divide",           "3:53", 493.88f},
        {"Stay",             "Kid LAROI",     "F*CK LOVE 3",      "2:21", 440.00f},
        {"Levitating",       "Dua Lipa",      "Future Nostalgia", "3:23", 392.00f},
        {"Peaches",          "Justin Bieber", "Justice",          "3:18", 349.23f},
        {"Good 4 U",         "Olivia Rodrigo","SOUR",             "2:58", 329.63f},
        {"Montero",          "Lil Nas X",     "Montero",          "2:17", 293.66f},
        {"Save Your Tears",  "The Weeknd",    "After Hours",      "3:35", 261.63f},
        {"Butter",           "BTS",           "Butter",           "2:44", 587.33f},
        {"Bad Habits",       "Ed Sheeran",    "Equals",           "3:51", 659.25f},
        {"Astronaut in Sea", "Masked Wolf",   "Astronaut in Sea", "2:54", 698.46f},
        {"Heat Waves",       "Glass Animals", "Dreamland",        "3:59", 311.13f},
    };

    public void loadDefaults() {
        songs.clear();
        for (Object[] d : DEFAULTS)
            songs.add(new Song((String)d[0],(String)d[1],(String)d[2],(String)d[3],(Float)d[4]));
    }
    public void addSong(Song s)              { songs.add(s); }
    public boolean removeSong(int i)         { if(i<0||i>=songs.size()) return false; songs.remove(i); return true; }
    public boolean updateSong(int i, Song s) { if(i<0||i>=songs.size()) return false; songs.set(i,s); return true; }
    public ArrayList<Song> getAllSongs()      { return songs; }
    public Song getSong(int i)               { return (i>=0&&i<songs.size())?songs.get(i):null; }
    public int size()                        { return songs.size(); }

    public ArrayList<Song> search(String q) {
        ArrayList<Song> r = new ArrayList<>(); String lq = q.toLowerCase();
        for (Song s : songs)  //ENCHNACED LOOP 
            if (s.getTitle().toLowerCase().contains(lq)||s.getArtist().toLowerCase().contains(lq)||s.getAlbum().toLowerCase().contains(lq)) r.add(s);
        return r;
    }
    public void saveToFile() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {
            for (Song s : songs) { bw.write(s.toCSV()); bw.newLine(); }
        }
    }
    public boolean loadFromFile() throws IOException {
        File f = new File(FILE); if (!f.exists()) return false;
        songs.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line=br.readLine())!=null)
                if (!line.isBlank()) { Song s=Song.fromCSV(line); if(s!=null) songs.add(s); }
        }
        return !songs.isEmpty();
    }
}

// ===================== AUDIO ENGINE =====================
class AudioEngine {
    private Clip clip; private Thread bgThread;
    private volatile boolean playing = false;
    private volatile float volumeGain = 0.75f;

    private static final float[][] SCALES = {
        {1f,1.122f,1.260f,1.335f,1.498f,1.682f,1.888f,2f},
        {1f,1.122f,1.189f,1.335f,1.498f,1.587f,1.782f,2f},
        {1f,1.122f,1.260f,1.498f,1.682f,2f,2.245f,2.520f},
        {1f,1.189f,1.335f,1.414f,1.498f,1.782f,2f,2.245f},
    };
    private static final int[][] MELODIES = {
        {0,2,4,7,4,2,0,-1,0,4,7,4,2,0,-1,-1},{0,0,4,4,5,5,4,-1,3,3,2,2,1,1,0,-1},
        {0,2,4,2,0,4,5,4,0,2,4,5,7,5,4,-1},{0,4,7,4,0,3,5,3,0,4,7,9,7,5,4,-1},
        {7,5,4,2,0,2,4,5,7,9,7,5,4,2,0,-1},{0,0,2,4,5,4,2,0,2,4,5,7,9,7,5,-1},
    };
    private static final float[][] BASS_PATTERNS = {
        {1f,1f,0.75f,1f},{1f,0f,1f,0.75f},{1f,1.5f,1f,0.5f},{1f,1f,1.25f,1f},
    };

     //SONGS WAVE SMOOTH
    private double sine(double a)     { return Math.sin(a); }
    private double triangle(double a) { double p=a%(2*Math.PI)/(2*Math.PI); return p<0.5?4*p-1:3-4*p; }
    private double saw(double a)      { return 2*(a%(2*Math.PI))/(2*Math.PI)-1; }

    private double envelope(int i,int total,int sr,double att,double dec,double sus,double rel) {
        double a=sr*att,d=sr*dec,r=sr*rel; int rs=total-(int)r;
        if(i<a) return i/a; if(i<a+d) return 1.0-(1.0-sus)*((i-a)/d);
        if(i<rs) return sus; if(i<total) return sus*((total-i)/r); return 0;
    }

    private byte[] buildMusicBuffer(float rootFreq) {
        int sr=44100; float bpm=90+(rootFreq%40); float beat=sr*60f/bpm;
        int total=(int)(beat*4*4); double[] buf=new double[total];
        int si=(int)(rootFreq/100)%SCALES.length, mi=(int)(rootFreq/70)%MELODIES.length, bi=(int)(rootFreq/50)%BASS_PATTERNS.length;
        float[] scale=SCALES[si]; int[] melody=MELODIES[mi]; float[] bassPat=BASS_PATTERNS[bi];
        float bassRoot=rootFreq/2f; int noteDur=(int)(beat/2);
        for(int pos=0;pos<total;pos++){
            int ni=(int)((pos/noteDur)%bassPat.length); float bFreq=bassRoot*bassPat[ni]; if(bFreq<50) continue;
            buf[pos]+=saw(2.0*Math.PI*pos*bFreq/sr)*envelope(pos%noteDur,noteDur,sr,0.01,0.05,0.7,0.1)*0.30;
        }
        int chordDur=(int)(beat*2); float[] cr={1f,1.260f,1.498f};
        for(int pos=0;pos<total;pos++){
            int ci=(pos/chordDur)%scale.length; double env=envelope(pos%chordDur,chordDur,sr,0.04,0.1,0.6,0.3);
            for(float ratio:cr) buf[pos]+=sine(2.0*Math.PI*pos*(rootFreq*scale[ci]*ratio/2)/sr)*env*0.12;
        }
        int mDur=(int)(beat/2);
        for(int pos=0;pos<total;pos++){
            int idx=(pos/mDur)%melody.length; int sidx=melody[idx]; if(sidx<0) continue;
            buf[pos]+=triangle(2.0*Math.PI*pos*(rootFreq*scale[sidx%scale.length])/sr)*envelope(pos%mDur,mDur,sr,0.005,0.02,0.75,0.08)*0.22;
        }
        java.util.Random rng=new java.util.Random(42);
        for(int pos=0;pos<total;pos++){
            int beatPos=(int)(pos%beat),beatNum=(int)(pos/beat)%4;
            boolean strong=(beatNum==0||beatNum==2); double hatEnv=0;
            if(beatPos<sr*0.025) hatEnv=Math.exp(-beatPos/(sr*0.008))*(strong?0.15:0.07);
            int six=(int)(pos%(beat/4)); if(six<sr*0.015) hatEnv+=Math.exp(-six/(sr*0.005))*0.04;
            buf[pos]+=(rng.nextDouble()*2-1)*hatEnv;
        }
        for(int pos=0;pos<total;pos++){
            int beatPos=(int)(pos%beat),beatNum=(int)(pos/beat)%4;
            if((beatNum==0||beatNum==2)&&beatPos<sr*0.08){
                double kf=80.0*Math.exp(-beatPos*30.0/sr),env=Math.exp(-beatPos*25.0/sr);
                buf[pos]+=Math.sin(2*Math.PI*pos*kf/sr)*env*0.45;
            }
        }
        for(int pos=0;pos<total;pos++){
            int beatNum=(int)(pos/beat)%4,beatPos=(int)(pos%beat);
            if((beatNum==1||beatNum==3)&&beatPos<sr*0.06){
                double env=Math.exp(-beatPos*35.0/sr);
                buf[pos]+=(Math.sin(2*Math.PI*pos*200.0/sr)*0.3+(rng.nextDouble()*2-1)*0.7)*env*0.28;
            }
        }
        double maxVal=0; for(double v:buf) if(Math.abs(v)>maxVal) maxVal=Math.abs(v); if(maxVal<0.001) maxVal=1;
        int fadeLen=Math.min((int)(sr*0.08),total/10); byte[] out=new byte[total*2];
        for(int i=0;i<total;i++){
            double fade=1.0;
            if(i<fadeLen) fade=(double)i/fadeLen; else if(i>total-fadeLen) fade=(double)(total-i)/fadeLen;
            short s16=(short)(buf[i]/maxVal*fade*0.92*28000);
            out[2*i]=(byte)(s16&0xff); out[2*i+1]=(byte)((s16>>8)&0xff);
        }
        return out;
    }

    public void play(float freq) {
        stop(); playing=true;
        bgThread=new Thread(()->{
            try {
                AudioFormat fmt=new AudioFormat(44100,16,1,true,false);
                byte[] data=buildMusicBuffer(freq);
                Clip c=AudioSystem.getClip(); c.open(fmt,data,0,data.length);
                applyGain(c,volumeGain); c.loop(Clip.LOOP_CONTINUOUSLY); c.start();
                synchronized(this){ clip=c; }
            } catch(Exception e){ System.err.println("Audio error: "+e.getMessage()); }
        },"AudioSynth");
        bgThread.setDaemon(true); bgThread.start();
    }
    public void stop() {
        playing=false; synchronized(this){ if(clip!=null){ clip.stop(); clip.close(); clip=null; } }
        if(bgThread!=null){ bgThread.interrupt(); bgThread=null; }
    }
    public void pause() { playing=false; synchronized(this){ if(clip!=null&&clip.isRunning()) clip.stop(); } }
    public void resume(float freq) {
        synchronized(this){
            if(clip!=null&&!clip.isRunning()){ clip.loop(Clip.LOOP_CONTINUOUSLY); clip.start(); playing=true; }
            else if(clip==null) play(freq);
        }
    }
    public boolean isPlaying() { return playing; }
    public void setVolume(float vol) {
        volumeGain=Math.max(0f,Math.min(1f,vol));
        synchronized(this){ if(clip!=null) applyGain(clip,volumeGain); }
    }
    private void applyGain(Clip c,float vol) {
        try {
            FloatControl fc=(FloatControl)c.getControl(FloatControl.Type.MASTER_GAIN);
            float min=fc.getMinimum(),max=fc.getMaximum();
            fc.setValue(Math.max(min,Math.min(max,(float)(min+(max-min)*Math.pow(vol,0.4)))));
        } catch(Exception ignored){}
    }
}

// ===================== MAIN CLASS =====================
public class MusicPlayer {

    static ArrayList<UserPlaylist> currentUserPlaylists = new ArrayList<>();
    static int currentPlaylistIndex       = -1;
    static int currentSongInPlaylistIndex = -1;
    static boolean isPlaylistPlaying      = false;

    static String loggedInUserName  = null;
    static String loggedInUserEmail = null;

    static final MusicLibrary library = new MusicLibrary();
    static final AudioEngine  audio   = new AudioEngine();

    static int     currentSongIdx = -1;
    static boolean isSongPlaying  = false;

    //MAKING THE BACKGROUND BLACK
    static JPanel darkPanel() { JPanel p=new JPanel(); p.setBackground(BG); return p; }

    //LOAD DEFAULT PLPAYLIST
    static void ensureDefaultPlaylists(String userEmail) {
        ArrayList<UserPlaylist> existing = PlaylistFileManager.loadPlaylists(userEmail);
        if (!existing.isEmpty()) return; 

        // Default playlist 1 – Top Hits
        UserPlaylist p1 = new UserPlaylist("Top Hits", userEmail);
        for (int i = 0; i < Math.min(4, library.size()); i++)
            p1.addSong(convertToPlaylistSong(library.getSong(i)));

        // Default playlist 2 – Chill Vibes
        UserPlaylist p2 = new UserPlaylist("Chill Vibes", userEmail);
        for (int i = 4; i < Math.min(8, library.size()); i++)
            p2.addSong(convertToPlaylistSong(library.getSong(i)));

        // Default playlist 3 – Late Night
        UserPlaylist p3 = new UserPlaylist("Late Night", userEmail);
        for (int i = 8; i < Math.min(12, library.size()); i++)
            p3.addSong(convertToPlaylistSong(library.getSong(i)));

        existing.add(p1); existing.add(p2); existing.add(p3);
        PlaylistFileManager.savePlaylists(userEmail, existing);
    }

    // ==================== WELCOME ====================
    static void showWelcomeScreen(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("Welcome");
        JPanel bg = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ((Graphics2D)g).setPaint(new GradientPaint(0,0,new Color(10,10,26),getWidth(),getHeight(),new Color(30,30,60)));
                g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        bg.setLayout(new BoxLayout(bg,BoxLayout.Y_AXIS));
        JLabel logo = new JLabel();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            java.net.URL u = MusicPlayer.class.getClassLoader().getResource("logo.png");
            if (u!=null) logo.setIcon(new ImageIcon(new ImageIcon(u).getImage().getScaledInstance(180,180,Image.SCALE_SMOOTH)));
            else { logo.setText("♪"); logo.setFont(new Font("Arial",Font.PLAIN,100)); logo.setForeground(ACCENT); }
        } catch(Exception ex) { logo.setText("♪"); logo.setFont(new Font("Arial",Font.PLAIN,100)); logo.setForeground(ACCENT); }
        JLabel name = new JLabel("UAN PLAYER");
        name.setFont(new Font("Impact",Font.BOLD,42)); name.setForeground(Color.WHITE); name.setAlignmentX(Component.CENTER_ALIGNMENT);
        tl.setFont(new Font("Arial",Font.BOLD,18)); tl.setForeground(Color.WHITE); tl.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton btnStart = createRoundedButton("Get Started",ACCENT,FG);
        JButton btnExit  = createRoundedButton("Exit",CARD,FG);
        Dimension bs=new Dimension(220,55);
        btnStart.setMaximumSize(bs); btnExit.setMaximumSize(bs);
        btnStart.setAlignmentX(Component.CENTER_ALIGNMENT); btnExit.setAlignmentX(Component.CENTER_ALIGNMENT);
        bg.add(Box.createVerticalGlue()); bg.add(Box.createVerticalStrut(40));
        bg.add(tl); bg.add(Box.createVerticalStrut(20)); bg.add(logo); bg.add(Box.createVerticalStrut(15));
        bg.add(name); bg.add(Box.createVerticalStrut(60)); bg.add(btnStart);
        bg.add(Box.createVerticalStrut(20)); bg.add(btnExit); bg.add(Box.createVerticalGlue());
        f.add(bg,BorderLayout.CENTER); f.revalidate(); f.repaint();
        btnStart.addActionListener(e -> showOptionScreen(f,cp,tl));
        btnExit.addActionListener(e -> { audio.stop(); System.exit(0); });
    }

    // ==================== OPTION ====================
    static void showOptionScreen(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("Get Started"); f.getContentPane().setBackground(BG);
        JPanel imgSec = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g); Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                try {
                    java.net.URL u=MusicPlayer.class.getResource("/portrait.png");
                    if(u!=null) g2.drawImage(new ImageIcon(u).getImage(),0,0,getWidth(),getHeight(),this);
                    else { g2.setColor(BG); g2.fillRect(0,0,getWidth(),getHeight()); }
                } catch(Exception ex){ g2.setColor(BG); g2.fillRect(0,0,getWidth(),getHeight()); }
                g2.setPaint(new GradientPaint(0,getHeight()-100,new Color(0,0,0,0),0,getHeight(),new Color(10,10,26,220)));
                g2.fillRect(0,getHeight()-100,getWidth(),100);
            }
        };
        imgSec.setPreferredSize(new Dimension(400,300)); imgSec.setOpaque(false);
        JPanel bot = new JPanel(); bot.setBackground(BG); bot.setLayout(new BoxLayout(bot,BoxLayout.Y_AXIS));
        bot.setBorder(BorderFactory.createEmptyBorder(25,30,30,30));
        JLabel tag = new JLabel("Listen to your favorite tracks...");
        tag.setFont(new Font("Arial",Font.BOLD,22)); tag.setForeground(FG); tag.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton loginBtn = createRoundedButton("Login",ACCENT,FG);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,55)); loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel lp = new JPanel(new FlowLayout(FlowLayout.CENTER,4,0)); lp.setOpaque(false);
        JLabel dh = new JLabel("Don't have account?"); dh.setForeground(SUBTEXT);
        JLabel su = new JLabel("Sign Up"); su.setForeground(ACCENT); su.setFont(new Font("Arial",Font.BOLD,13));
        su.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        su.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showCreateAccountScreen(f,cp,tl); } });
        lp.add(dh); lp.add(su);
        bot.add(tag); bot.add(Box.createVerticalStrut(25)); bot.add(loginBtn); bot.add(Box.createVerticalStrut(15)); bot.add(lp);
        JPanel full = new JPanel(new BorderLayout()); full.setBackground(BG);
        full.add(imgSec,BorderLayout.NORTH); full.add(bot,BorderLayout.CENTER);
        f.add(full,BorderLayout.CENTER); f.revalidate(); f.repaint();
        loginBtn.addActionListener(ev -> showSignInScreen(f,cp,tl));
    }

    // ==================== SIGN IN ====================
    static void showSignInScreen(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("Sign In"); f.getContentPane().setBackground(BG);
        
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(BG); topBar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        
        JButton back=new JButton("←"); back.setFont(new Font("Arial",Font.BOLD,20)); back.setForeground(FG);
        
        back.setBackground(CARD); back.setFocusPainted(false); back.setBorderPainted(false);
        
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        topBar.add(back,BorderLayout.WEST);
        
        JPanel form=darkPanel(); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        
        form.setBorder(BorderFactory.createEmptyBorder(50,60,50,60));
        
        JLabel t1=new JLabel("Sign In",SwingConstants.CENTER); t1.setFont(new Font("Arial",Font.BOLD,26)); t1.setForeground(FG); t1.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel t2=new JLabel("Welcome Back",SwingConstants.CENTER); t2.setFont(new Font("Arial",Font.BOLD,18)); t2.setForeground(FG); t2.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel t3=new JLabel("Sign in to continue",SwingConstants.CENTER); t3.setFont(new Font("Arial",Font.PLAIN,14)); t3.setForeground(SUBTEXT); t3.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextField emailF=createPlaceholderField("Email"); emailF.setMaximumSize(new Dimension(350,55)); emailF.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPasswordField passF=createPlaceholderPassword("Password"); passF.setMaximumSize(new Dimension(350,55)); passF.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton loginBtn=createRoundedButton("Log In",ACCENT,FG); loginBtn.setMaximumSize(new Dimension(350,55)); loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
       
        JPanel lr=new JPanel(new FlowLayout(FlowLayout.CENTER,4,0)); lr.setOpaque(false);
        
        JLabel na=new JLabel("Don't have an account?"); na.setForeground(FG);
        
        
        JLabel su=new JLabel("Sign Up"); su.setForeground(ACCENT); su.setFont(new Font("Arial",Font.BOLD,13));
        
        su.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        su.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showCreateAccountScreen(f,cp,tl); } });
        
        lr.add(na); lr.add(su);
        
        form.add(t1); form.add(Box.createVerticalStrut(10)); form.add(t2); form.add(t3);
        
        form.add(Box.createVerticalStrut(30)); form.add(emailF); form.add(Box.createVerticalStrut(15));
        
        form.add(passF); form.add(Box.createVerticalStrut(25)); form.add(loginBtn);
        
        form.add(Box.createVerticalStrut(20)); form.add(lr);
        
        f.add(topBar,BorderLayout.NORTH); f.add(form,BorderLayout.CENTER); f.revalidate(); f.repaint();
        
        back.addActionListener(ev -> showOptionScreen(f,cp,tl));
        
        loginBtn.addActionListener(ev -> {
        
            String email=emailF.getText(), pass=new String(passF.getPassword());
            
            if(email.equals("Email")||email.isEmpty()){ JOptionPane.showMessageDialog(f,"Please enter your email!"); return; }
            if(pass.equals("Password")||pass.isEmpty()){ JOptionPane.showMessageDialog(f,"Please enter your password!"); return; }
            boolean found=false; String foundName=email.split("@")[0];
            File uf=new File("users.txt");
            if(!uf.exists()){ JOptionPane.showMessageDialog(f,"No users found. Please create an account first!"); return; }
            try(BufferedReader br=new BufferedReader(new FileReader(uf))){
                String line;
                while((line=br.readLine())!=null){
                    String[] p=line.split(",");
                    if(p.length>=3&&p[1].equals(email)&&p[2].equals(pass)){ found=true; foundName=p[0]; break; }
                }
            } catch(IOException ex){ JOptionPane.showMessageDialog(f,"Error reading user data!"); return; }
            if(found){
                loggedInUserName=foundName; loggedInUserEmail=email;
                // Create default playlists on first login
                ensureDefaultPlaylists(email);
                JOptionPane.showMessageDialog(f,"Login successful! Welcome, "+loggedInUserName+"!");
                showDashboard(f,cp,tl,loggedInUserName,loggedInUserEmail);
            } else JOptionPane.showMessageDialog(f,"Invalid email or password!");
        });
    }

    // ==================== SIGN UP ====================
    static void showCreateAccountScreen(JFrame f, JPanel cp, JLabel tl) {
        
        f.getContentPane().removeAll(); f.setTitle("Create Account"); f.getContentPane().setBackground(BG);
        
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(BG); topBar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        
        JButton back=new JButton("←"); back.setFont(new Font("Arial",Font.BOLD,20)); back.setForeground(FG);
        
        back.setBackground(CARD); back.setFocusPainted(false); back.setBorderPainted(false);
        
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        topBar.add(back,BorderLayout.WEST);
        
        JPanel form=darkPanel(); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        
        form.setBorder(BorderFactory.createEmptyBorder(50,60,50,60));
        
        JLabel t1=new JLabel("Create Account",SwingConstants.CENTER); t1.setFont(new Font("Arial",Font.BOLD,26)); t1.setForeground(FG); t1.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel t2=new JLabel("Join UAN Player today",SwingConstants.CENTER); t2.setFont(new Font("Arial",Font.PLAIN,14)); t2.setForeground(SUBTEXT); t2.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextField nameF=createPlaceholderField("Name"), emailF=createPlaceholderField("Email");
        
        JPasswordField passF=createPlaceholderPassword("Password"), confF=createPlaceholderPassword("Confirm Password");
        
        for(JComponent c:new JComponent[]{nameF,emailF,passF,confF}){ c.setMaximumSize(new Dimension(350,55)); c.setAlignmentX(Component.CENTER_ALIGNMENT); }
        
        JButton signUpBtn=createRoundedButton("Sign Up",ACCENT,FG); signUpBtn.setMaximumSize(new Dimension(350,55)); signUpBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel lr=new JPanel(new FlowLayout(FlowLayout.CENTER,4,0)); lr.setOpaque(false);
        
        JLabel al=new JLabel("Already have an account?"); al.setForeground(FG);
        
        JLabel li=new JLabel("Log In"); li.setForeground(ACCENT); li.setFont(new Font("Arial",Font.BOLD,13));
        
        li.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        li.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showSignInScreen(f,cp,tl); } });
        
        lr.add(al); lr.add(li);
        
        form.add(t1); form.add(Box.createVerticalStrut(5)); form.add(t2); form.add(Box.createVerticalStrut(25));
        
        form.add(nameF); form.add(Box.createVerticalStrut(15)); form.add(emailF); form.add(Box.createVerticalStrut(15));
        
        form.add(passF); form.add(Box.createVerticalStrut(15)); form.add(confF); form.add(Box.createVerticalStrut(25));
        
        form.add(signUpBtn); form.add(Box.createVerticalStrut(20)); form.add(lr);
        
        f.add(topBar,BorderLayout.NORTH); f.add(form,BorderLayout.CENTER); f.revalidate(); f.repaint();
        
        back.addActionListener(ev -> showOptionScreen(f,cp,tl));
        signUpBtn.addActionListener(ev -> {
            String name=nameF.getText(),email=emailF.getText(),
                   pass=new String(passF.getPassword()),conf=new String(confF.getPassword());
            if(name.equals("Name")||name.isEmpty()){JOptionPane.showMessageDialog(f,"Please enter your name!"); return;}
            if(email.equals("Email")||email.isEmpty()){JOptionPane.showMessageDialog(f,"Please enter your email!"); return;}
            if(!email.contains("@")){JOptionPane.showMessageDialog(f,"Invalid email format!"); return;}
            if(pass.equals("Password")||pass.isEmpty()){JOptionPane.showMessageDialog(f,"Please enter a password!"); return;}
            if(!pass.equals(conf)){JOptionPane.showMessageDialog(f,"Passwords do not match!"); return;}
            File uf=new File("users.txt");
            if(uf.exists()){
                try(BufferedReader br=new BufferedReader(new FileReader(uf))){
                    String line;
                    while((line=br.readLine())!=null){
                        String[] p=line.split(",");
                        if(p.length>=2&&p[1].equals(email)){JOptionPane.showMessageDialog(f,"User already exists!"); return;}
                    }
                }catch(IOException ex){JOptionPane.showMessageDialog(f,"Error reading user data!"); return;}
            }
            try(FileWriter fw=new FileWriter("users.txt",true)){ fw.write(name+","+email+","+pass+"\n"); }
            catch(Exception ex){JOptionPane.showMessageDialog(f,"Error saving user!"); return;}
            JOptionPane.showMessageDialog(f,"Account created! Please sign in.");
            showSignInScreen(f,cp,tl);
        });
    }

    // ==================== DASHBOARD ====================
    static void showDashboard(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        f.getContentPane().removeAll(); f.setTitle("Dashboard"); f.getContentPane().setBackground(BG);

        // TOP BAR
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(CARD); topBar.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));
        JPanel leftTop=new JPanel(); leftTop.setOpaque(false); leftTop.setLayout(new BoxLayout(leftTop,BoxLayout.Y_AXIS));
        JLabel greet=new JLabel("Good Evening"); greet.setFont(new Font("Arial",Font.PLAIN,12)); greet.setForeground(SUBTEXT);
        JLabel nameL=new JLabel(userName); nameL.setFont(new Font("Arial",Font.BOLD,18)); nameL.setForeground(FG);
        leftTop.add(greet); leftTop.add(nameL);
        JPanel avatar=new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT); g2.fillOval(0,0,42,42); g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,18));
                FontMetrics fm=g2.getFontMetrics(); String lt=userName.substring(0,1).toUpperCase();
                g2.drawString(lt,(42-fm.stringWidth(lt))/2,28); g2.dispose();
            }
        };
        avatar.setOpaque(false); avatar.setPreferredSize(new Dimension(42,42)); avatar.setMinimumSize(new Dimension(42,42)); avatar.setMaximumSize(new Dimension(42,42));
        avatar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        avatar.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showUserProfile(f,cp,tl,userName,userEmail); } });
        topBar.add(leftTop,BorderLayout.WEST); topBar.add(avatar,BorderLayout.EAST);

        // CONTENT
        JPanel content=new JPanel(); content.setBackground(BG); content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        // SEARCH BAR
        JPanel searchBar=new JPanel(new BorderLayout()){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),30,30); g2.dispose();
            }
        };
        searchBar.setOpaque(false); searchBar.setMaximumSize(new Dimension(Integer.MAX_VALUE,45)); searchBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchBar.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        JLabel searchIcon=new JLabel("Search:  "); searchIcon.setForeground(SUBTEXT);
        JTextField searchField=new JTextField("Search songs, artists...");
        searchField.setForeground(SUBTEXT); searchField.setBackground(CARD); searchField.setBorder(null); searchField.setOpaque(false);
        searchField.setFont(new Font("Arial",Font.PLAIN,13));
        searchField.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){ if(searchField.getText().equals("Search songs, artists...")){ searchField.setText(""); searchField.setForeground(FG); } }
            public void focusLost(FocusEvent e){ if(searchField.getText().isEmpty()){ searchField.setText("Search songs, artists..."); searchField.setForeground(SUBTEXT); } }
        });
        searchBar.add(searchIcon,BorderLayout.WEST); searchBar.add(searchField,BorderLayout.CENTER);

        // FEATURED BANNER
        Song feat=library.getSong(0);
        String bSong=feat!=null?feat.getTitle():"Top Hits 2025", bArt=feat!=null?feat.getArtist():"Various Artists";
        JPanel banner=new JPanel(new BorderLayout()){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(80,40,160),getWidth(),getHeight(),new Color(40,80,200)));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20); g2.dispose();
            }
        };
        banner.setOpaque(false); banner.setMaximumSize(new Dimension(Integer.MAX_VALUE,100)); banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));
        JPanel bannerText=new JPanel(); bannerText.setOpaque(false); bannerText.setLayout(new BoxLayout(bannerText,BoxLayout.Y_AXIS));
        JLabel bLabel=new JLabel("Now Trending"); bLabel.setFont(new Font("Arial",Font.PLAIN,11)); bLabel.setForeground(new Color(200,200,255));
        JLabel bSongL=new JLabel(bSong); bSongL.setFont(new Font("Arial",Font.BOLD,18)); bSongL.setForeground(FG);
        JLabel bArtL=new JLabel(bArt); bArtL.setFont(new Font("Arial",Font.PLAIN,12)); bArtL.setForeground(new Color(200,200,255));
        bannerText.add(bLabel); bannerText.add(bSongL); bannerText.add(bArtL);
        JButton playBanner=new JButton("▶ Play"){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255,50)); g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                super.paintComponent(g); g2.dispose();
            }
        };
        playBanner.setForeground(FG); playBanner.setOpaque(false); playBanner.setContentAreaFilled(false);
        playBanner.setBorderPainted(false); playBanner.setFocusPainted(false);
        playBanner.setFont(new Font("Arial",Font.BOLD,13)); playBanner.setPreferredSize(new Dimension(80,35));
        playBanner.addActionListener(e -> showNowPlaying(f,cp,tl,userName,userEmail,0));
        banner.add(bannerText,BorderLayout.WEST); banner.add(playBanner,BorderLayout.EAST);

        // TOP TRENDING (3 song cards)
        JLabel trendLbl=new JLabel("Top Trending"); trendLbl.setFont(new Font("Arial",Font.BOLD,16)); trendLbl.setForeground(FG); trendLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        Color[] cardColors={new Color(60,30,100),new Color(20,60,120),new Color(100,30,60)};
        JPanel trendGrid=new JPanel(new GridLayout(1,3,10,0));
        trendGrid.setOpaque(false); trendGrid.setAlignmentX(Component.LEFT_ALIGNMENT); trendGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,120));
        for(int i=0;i<Math.min(3,library.size());i++){
            final Song s=library.getSong(i); final Color cc=cardColors[i]; final int si=i;
            JPanel card=new JPanel(new BorderLayout()){
                protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(cc); g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15);
                    g2.setColor(new Color(255,255,255,40)); g2.fillOval(getWidth()/2-15,10,30,30);
                    g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,12)); g2.drawString("▶",getWidth()/2-5,30); g2.dispose();
                }
            };
            card.setOpaque(false); card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); card.setBorder(BorderFactory.createEmptyBorder(55,6,6,6));
            card.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showNowPlaying(f,cp,tl,userName,userEmail,si); } });
            JPanel ci=new JPanel(); ci.setOpaque(false); ci.setLayout(new BoxLayout(ci,BoxLayout.Y_AXIS));
            JLabel sn=new JLabel(shortenDash(s.getTitle(),14)); sn.setFont(new Font("Arial",Font.BOLD,10)); sn.setForeground(FG);
            JLabel an=new JLabel(shortenDash(s.getArtist(),14)); an.setFont(new Font("Arial",Font.PLAIN,9)); an.setForeground(new Color(180,180,220));
            ci.add(sn); ci.add(an); card.add(ci,BorderLayout.SOUTH); trendGrid.add(card);
        }

        // ── YOUR PLAYLISTS (replaces hardcoded charts) ──────────────
        // Load fresh from file so it's always current
        ArrayList<UserPlaylist> dashPlaylists = PlaylistFileManager.loadPlaylists(userEmail);

        JLabel plLabel=new JLabel("Your Playlists"); plLabel.setFont(new Font("Arial",Font.BOLD,16)); plLabel.setForeground(FG); plLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        Color[] plColors={new Color(50,50,200),new Color(40,120,80),new Color(140,60,20),new Color(180,50,150),new Color(20,150,180)};

        JPanel plGrid;
        int plCount=Math.min(3,dashPlaylists.size());
        if(plCount==0){
            // No playlists yet — show a placeholder
            plGrid=new JPanel(); plGrid.setOpaque(false); plGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
            plGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));
            JLabel none=new JLabel("No playlists yet — create one in the Playlists tab!");
            none.setForeground(SUBTEXT); plGrid.add(none);
        } else {
            plGrid=new JPanel(new GridLayout(1,plCount,10,0));
            plGrid.setOpaque(false); plGrid.setAlignmentX(Component.LEFT_ALIGNMENT); plGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));
            for(int i=0;i<plCount;i++){
                final UserPlaylist pl=dashPlaylists.get(i); final Color plc=plColors[i%plColors.length]; final int pidx=i;
                JPanel plCard=new JPanel(){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(plc); g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15); g2.dispose();
                    }
                };
                plCard.setLayout(new BoxLayout(plCard,BoxLayout.Y_AXIS)); plCard.setOpaque(false);
                plCard.setBorder(BorderFactory.createEmptyBorder(10,8,8,8)); plCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                JLabel pn=new JLabel(shortenDash(pl.getName(),14)); pn.setFont(new Font("Arial",Font.BOLD,10)); pn.setForeground(FG);
                JLabel ps=new JLabel(pl.getSongs().size()+" songs"); ps.setFont(new Font("Arial",Font.PLAIN,9)); ps.setForeground(new Color(200,200,230));
                plCard.add(pn); plCard.add(Box.createVerticalStrut(4)); plCard.add(ps);
                // Click opens the playlist detail screen
                plCard.addMouseListener(new MouseAdapter(){
                    public void mouseClicked(MouseEvent e){
                        currentUserPlaylists=dashPlaylists;
                        currentPlaylistIndex=pidx;
                        showPlaylistDetailScreen(f,cp,tl,userName,userEmail);
                    }
                });
                plGrid.add(plCard);
            }
        }

        // RECENTLY PLAYED (songs 4-6)
        JLabel recLbl=new JLabel("Recently Played"); recLbl.setFont(new Font("Arial",Font.BOLD,16)); recLbl.setForeground(FG); recLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel recPanel=new JPanel(); recPanel.setOpaque(false); recPanel.setLayout(new BoxLayout(recPanel,BoxLayout.Y_AXIS));
        recPanel.setAlignmentX(Component.LEFT_ALIGNMENT); recPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE,Integer.MAX_VALUE));
        int rs=Math.min(3,library.size()), re=Math.min(rs+3,library.size());
        for(int i=rs;i<re;i++){
            final Song song=library.getSong(i); final int si=i;
            JPanel row=new JPanel(new BorderLayout()){
                protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12); g2.dispose();
                }
            };
            row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,55)); row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(BorderFactory.createEmptyBorder(6,10,6,10)); row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ showNowPlaying(f,cp,tl,userName,userEmail,si); } });
            JPanel thumb=new JPanel(){
                protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ACCENT); g2.fillRoundRect(0,0,36,36,10,10);
                    g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,14)); g2.drawString("♪",10,24); g2.dispose();
                }
            };
            thumb.setOpaque(false); thumb.setPreferredSize(new Dimension(36,36)); thumb.setMinimumSize(new Dimension(36,36)); thumb.setMaximumSize(new Dimension(36,36));
            JPanel info=new JPanel(); info.setOpaque(false); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
            JLabel st=new JLabel(song.getTitle()); st.setFont(new Font("Arial",Font.BOLD,12)); st.setForeground(FG);
            JLabel sa=new JLabel(song.getArtist()); sa.setFont(new Font("Arial",Font.PLAIN,10)); sa.setForeground(SUBTEXT);
            info.add(st); info.add(sa);
            JPanel right=new JPanel(); right.setOpaque(false); right.setLayout(new BoxLayout(right,BoxLayout.Y_AXIS));
            JLabel dur=new JLabel(song.getDuration()); dur.setFont(new Font("Arial",Font.PLAIN,10)); dur.setForeground(SUBTEXT); dur.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel pi=new JLabel("▶"); pi.setForeground(ACCENT); pi.setFont(new Font("Arial",Font.BOLD,13)); pi.setAlignmentX(Component.CENTER_ALIGNMENT);
            right.add(dur); right.add(pi);
            JPanel iw=new JPanel(new FlowLayout(FlowLayout.LEFT,10,2)); iw.setOpaque(false);
            iw.add(thumb); iw.add(info);
            row.add(iw,BorderLayout.WEST); row.add(right,BorderLayout.EAST);
            recPanel.add(row); recPanel.add(Box.createVerticalStrut(8));
        }

        content.add(searchBar);        content.add(Box.createVerticalStrut(12));
        content.add(banner);           content.add(Box.createVerticalStrut(18));
        content.add(trendLbl);         content.add(Box.createVerticalStrut(8));
        content.add(trendGrid);        content.add(Box.createVerticalStrut(18));
        content.add(plLabel);          content.add(Box.createVerticalStrut(8));
        content.add(plGrid);           content.add(Box.createVerticalStrut(18));
        content.add(recLbl);           content.add(Box.createVerticalStrut(8));
        content.add(recPanel);         content.add(Box.createVerticalStrut(20));

        JScrollPane sp=new JScrollPane(content);
        sp.setBorder(null); sp.getViewport().setBackground(BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(12);

        f.add(topBar,BorderLayout.NORTH);
        f.add(sp,BorderLayout.CENTER);
        f.add(buildBottomNav(f,cp,tl,userName,userEmail,"Home"),BorderLayout.SOUTH);
        f.revalidate(); f.repaint();
    }

    // ==================== LIBRARY SCREEN ====================
    static int[] libEditIdx={-1};

    static void showLibraryScreen(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        f.getContentPane().removeAll(); f.setTitle("Song Library"); f.getContentPane().setBackground(BG);
        Color ACCENTB=new Color(120,110,255),TPRI=new Color(240,240,255),TSEC=new Color(150,150,185);
        Color ROWSEL=new Color(55,50,130),ROWALT=new Color(20,22,40);
        Color GREEN_C=new Color(40,200,100),RED_C=new Color(220,60,60),AMBER_C=new Color(255,170,30);
        JPanel top=new JPanel(new BorderLayout()); top.setBackground(BG); top.setBorder(BorderFactory.createEmptyBorder(14,14,6,14));
        JButton bBack=createRoundedButton("< Back",CARD,FG); bBack.setPreferredSize(new Dimension(82,32));
        bBack.addActionListener(e -> showDashboard(f,cp,tl,userName,userEmail));
        JLabel tit=new JLabel("  Song Library"); tit.setFont(new Font("SansSerif",Font.BOLD,18)); tit.setForeground(TPRI);
        JSeparator sep=new JSeparator(); sep.setForeground(ACCENT);
        top.add(bBack,BorderLayout.WEST); top.add(tit,BorderLayout.CENTER); top.add(sep,BorderLayout.SOUTH);
        f.add(top,BorderLayout.NORTH);
        JPanel wrap=new JPanel(new BorderLayout(0,8)); wrap.setBackground(BG); wrap.setBorder(BorderFactory.createEmptyBorder(8,14,6,14));
        JPanel formCard=new JPanel(new GridBagLayout()); formCard.setBackground(CARD);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            new AbstractBorder(){
                public void paintBorder(Component c,Graphics g0,int x,int y,int w,int h){
                    Graphics2D g=(Graphics2D)g0.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(new Color(48,44,98)); g.setStroke(new BasicStroke(1.2f));
                    g.drawRoundRect(x,y,w-1,h-1,14,14); g.dispose();
                }
                public Insets getBorderInsets(Component c){ return new Insets(7,7,7,7); }
            }, BorderFactory.createEmptyBorder(12,14,12,14)
        ));
        GridBagConstraints gbc=new GridBagConstraints();
        gbc.insets=new Insets(4,4,4,4); gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1;
        JTextField tfTitle=createPlaceholderField("Title"),tfArtist=createPlaceholderField("Artist"),
                   tfAlbum=createPlaceholderField("Album"),tfDuration=createPlaceholderField("Duration (m:ss)"),
                   tfSearch=createPlaceholderField("Search songs...");
        for(JTextField ff:new JTextField[]{tfTitle,tfArtist,tfAlbum,tfDuration,tfSearch}){
            ff.setBackground(new Color(26,28,48)); ff.setForeground(TPRI); ff.setCaretColor(TPRI);
            ff.setMaximumSize(new Dimension(Integer.MAX_VALUE,34)); ff.setPreferredSize(new Dimension(148,34));
        }
        gbc.gridx=0;gbc.gridy=0;gbc.gridwidth=1; formCard.add(tfTitle,gbc);
        gbc.gridx=1; formCard.add(tfArtist,gbc);
        gbc.gridx=0;gbc.gridy=1; formCard.add(tfAlbum,gbc);
        gbc.gridx=1; formCard.add(tfDuration,gbc);
        gbc.gridx=0;gbc.gridy=2;gbc.gridwidth=2; formCard.add(tfSearch,gbc);
        JButton btnAdd=createRoundedButton("Add",GREEN_C,Color.WHITE),btnUpdate=createRoundedButton("Update",AMBER_C,Color.BLACK),
                btnDelete=createRoundedButton("Delete",RED_C,Color.WHITE),btnSearch=createRoundedButton("Search",new Color(55,95,195),Color.WHITE),
                btnClear=createRoundedButton("Clear",new Color(52,54,88),Color.WHITE);
        for(JButton b:new JButton[]{btnAdd,btnUpdate,btnDelete,btnSearch,btnClear}) b.setFont(new Font("SansSerif",Font.BOLD,11));
        JPanel btns=new JPanel(new GridLayout(1,5,6,0)); btns.setOpaque(false);
        btns.add(btnAdd);btns.add(btnUpdate);btns.add(btnDelete);btns.add(btnSearch);btns.add(btnClear);
        gbc.gridx=0;gbc.gridy=3;gbc.gridwidth=2;gbc.insets=new Insets(8,4,0,4); formCard.add(btns,gbc);
        wrap.add(formCard,BorderLayout.NORTH);
        String[] cols={"#","Title","Artist","Album","Dur"};
        DefaultTableModel tm=new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){ return false; } };
        JTable table=new JTable(tm);
        table.setBackground(BG);table.setForeground(TPRI);table.setSelectionBackground(ROWSEL);
        table.setSelectionForeground(Color.WHITE);table.setGridColor(new Color(30,32,55));
        table.setRowHeight(32);table.setFont(new Font("SansSerif",Font.PLAIN,12));
        table.setShowHorizontalLines(true);table.setShowVerticalLines(false);table.setIntercellSpacing(new Dimension(0,1));
        JTableHeader th=table.getTableHeader();th.setBackground(CARD);th.setForeground(ACCENTB);
        th.setFont(new Font("SansSerif",Font.BOLD,12));th.setBorder(BorderFactory.createMatteBorder(0,0,1,0,ACCENT));
        int[] ws={26,110,90,88,46};
        for(int i=0;i<ws.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(ws[i]);
        Color fROWALT=ROWALT;
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object val,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,val,sel,foc,row,col);
                setBackground(sel?ROWSEL:(row%2==0?BG:fROWALT)); setForeground(col==0?TSEC:TPRI);
                setBorder(BorderFactory.createEmptyBorder(0,8,0,8)); return this;
            }
        });
        JLabel lblStatus=new JLabel("Ready"); lblStatus.setFont(new Font("SansSerif",Font.ITALIC,11)); lblStatus.setForeground(TSEC);
        Runnable refresh=()->{
            tm.setRowCount(0);
            for(int i=0;i<library.size();i++){
                Song s=library.getSong(i);
                tm.addRow(new Object[]{i+1,s.getTitle(),s.getArtist(),s.getAlbum(),s.getDuration()});
            }
        };
        refresh.run();
        table.getSelectionModel().addListSelectionListener(ev->{
            if(ev.getValueIsAdjusting()) return;
            int row=table.getSelectedRow(); if(row<0) return;
            int mi=table.convertRowIndexToModel(row);
            libEditIdx[0]=(int)tm.getValueAt(mi,0)-1;
            Song s=library.getSong(libEditIdx[0]); if(s==null) return;
            tfTitle.setText(s.getTitle());tfArtist.setText(s.getArtist());tfAlbum.setText(s.getAlbum());tfDuration.setText(s.getDuration());
            lblStatus.setText("Editing: "+s.getTitle()+" (double-click to play)"); lblStatus.setForeground(TSEC);
        });
        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2){
                    int row=table.getSelectedRow(); if(row<0) return;
                    int mi=table.convertRowIndexToModel(row);
                    int idx=(int)tm.getValueAt(mi,0)-1;
                    showNowPlaying(f,cp,tl,userName,userEmail,idx);
                }
            }
        });
        btnAdd.addActionListener(e->{
            String t=tfTitle.getText().trim(),a=tfArtist.getText().trim(),al=tfAlbum.getText().trim(),d=tfDuration.getText().trim();
            if(t.isEmpty()||t.equals("Title")){lblStatus.setText("Title required.");lblStatus.setForeground(RED_C);return;}
            if(a.isEmpty()||a.equals("Artist")){lblStatus.setText("Artist required.");lblStatus.setForeground(RED_C);return;}
            if(al.isEmpty()||al.equals("Album")) al="Unknown";
            if(d.isEmpty()||d.equals("Duration (m:ss)")) d="3:00";
            if(!d.matches("\\d+:\\d{2}")){lblStatus.setText("Duration must be m:ss");lblStatus.setForeground(RED_C);return;}
            library.addSong(new Song(t,a,al,d,Math.abs(t.hashCode()%500)+200f));
            try{library.saveToFile();}catch(IOException ex){lblStatus.setText("Save failed.");}
            refresh.run(); tfTitle.setText("");tfArtist.setText("");tfAlbum.setText("");tfDuration.setText("");
            lblStatus.setText("Added: "+t); lblStatus.setForeground(TSEC);
        });
        btnUpdate.addActionListener(e->{
            if(libEditIdx[0]<0){lblStatus.setText("Select a row first.");lblStatus.setForeground(RED_C);return;}
            String t=tfTitle.getText().trim(),a=tfArtist.getText().trim(),al=tfAlbum.getText().trim(),d=tfDuration.getText().trim();
            if(t.isEmpty()||t.equals("Title")){lblStatus.setText("Title required.");lblStatus.setForeground(RED_C);return;}
            if(a.isEmpty()||a.equals("Artist")){lblStatus.setText("Artist required.");lblStatus.setForeground(RED_C);return;}
            if(!d.matches("\\d+:\\d{2}")){lblStatus.setText("Duration must be m:ss");lblStatus.setForeground(RED_C);return;}
            library.updateSong(libEditIdx[0],new Song(t,a,al,d,Math.abs(t.hashCode()%500)+200f));
            try{library.saveToFile();}catch(IOException ex){lblStatus.setText("Save failed.");}
            refresh.run(); libEditIdx[0]=-1; table.clearSelection();
            lblStatus.setText("Updated successfully."); lblStatus.setForeground(TSEC);
        });
        btnDelete.addActionListener(e->{
            int row=table.getSelectedRow(); if(row<0){lblStatus.setText("Select a row to delete.");lblStatus.setForeground(RED_C);return;}
            int mi=table.convertRowIndexToModel(row),idx=(int)tm.getValueAt(mi,0)-1;
            String name=library.getSong(idx).getTitle();
            if(JOptionPane.showConfirmDialog(f,"Delete: "+name+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                library.removeSong(idx);
                try{library.saveToFile();}catch(IOException ex){lblStatus.setText("Save failed.");}
                refresh.run(); libEditIdx[0]=-1; table.clearSelection();
                lblStatus.setText("Deleted: "+name); lblStatus.setForeground(TSEC);
            }
        });
        btnSearch.addActionListener(e->{
            String q=tfSearch.getText().trim();
            if(q.isEmpty()||q.equals("Search songs...")){refresh.run();lblStatus.setText("All "+library.size()+" songs.");lblStatus.setForeground(TSEC);return;}
            ArrayList<Song> res=library.search(q); tm.setRowCount(0);
            ArrayList<Song> all=library.getAllSongs();
            for(Song s:res){ int ri=all.indexOf(s)+1; tm.addRow(new Object[]{ri,s.getTitle(),s.getArtist(),s.getAlbum(),s.getDuration()}); }
            lblStatus.setText("Found "+res.size()+" result(s)."); lblStatus.setForeground(TSEC);
        });
        tfSearch.addActionListener(e -> btnSearch.doClick());
        btnClear.addActionListener(e->{
            tfTitle.setText("");tfArtist.setText("");tfAlbum.setText("");tfDuration.setText("");tfSearch.setText("");
            refresh.run(); libEditIdx[0]=-1; table.clearSelection();
            lblStatus.setText("Cleared."); lblStatus.setForeground(TSEC);
        });
        JScrollPane sp=new JScrollPane(table); sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(BG); wrap.add(sp,BorderLayout.CENTER);
        JPanel sb=new JPanel(new BorderLayout()); sb.setBackground(CARD); sb.setBorder(BorderFactory.createEmptyBorder(5,14,7,14));
        sb.add(lblStatus,BorderLayout.CENTER);
        f.add(wrap,BorderLayout.CENTER); f.add(sb,BorderLayout.SOUTH); f.revalidate(); f.repaint();
    }

    // ==================== NOW PLAYING ====================
    static javax.swing.Timer npProgressTimer=null, npArtTimer=null;
    static float npArtAngle=0f; static int npElapsed=0, npTotalSec=180;

    static void showNowPlaying(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail, int songIdx) {
        if(npProgressTimer!=null){npProgressTimer.stop();npProgressTimer=null;}
        if(npArtTimer!=null){npArtTimer.stop();npArtTimer=null;}
        f.getContentPane().removeAll(); f.setTitle("Now Playing"); f.getContentPane().setBackground(BG);
        Color ACCENTB=new Color(120,110,255),TPRI=new Color(240,240,255),TSEC=new Color(150,150,185);
        Song song=library.getSong(songIdx);
        if(song==null){showDashboard(f,cp,tl,userName,userEmail);return;}
        currentSongIdx=songIdx; npElapsed=0; npTotalSec=song.getTotalSeconds();
        JPanel top=new JPanel(new BorderLayout()); top.setBackground(BG); top.setBorder(BorderFactory.createEmptyBorder(14,14,6,14));
        JButton bBack=createRoundedButton("< Back",CARD,FG); bBack.setPreferredSize(new Dimension(72,28));
        bBack.addActionListener(e->{
            audio.stop(); isSongPlaying=false;
            if(npProgressTimer!=null){npProgressTimer.stop();npProgressTimer=null;}
            if(npArtTimer!=null){npArtTimer.stop();npArtTimer=null;}
            showDashboard(f,cp,tl,userName,userEmail);
        });
        JLabel head=new JLabel("Now Playing"); head.setFont(new Font("SansSerif",Font.BOLD,16)); head.setForeground(TSEC); head.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel snum=new JLabel((songIdx+1)+" / "+library.size()); snum.setFont(new Font("SansSerif",Font.PLAIN,12)); snum.setForeground(TSEC);
        top.add(bBack,BorderLayout.WEST); top.add(head,BorderLayout.CENTER); top.add(snum,BorderLayout.EAST);
        f.add(top,BorderLayout.NORTH);
        JPanel center=new JPanel(); center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));
        center.setBackground(BG); center.setBorder(BorderFactory.createEmptyBorder(8,24,16,24));
        float[] aah={0f};
        JPanel npArt=new JPanel(){
            protected void paintComponent(Graphics g0){
                Graphics2D g=(Graphics2D)g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int cx=getWidth()/2,cy=getHeight()/2,r=Math.min(cx,cy)-6;
                g.setColor(new Color(0,0,0,90)); g.fillOval(cx-r+5,cy-r+8,r*2,r*2);
                g.rotate(Math.toRadians(aah[0]),cx,cy);
                g.setPaint(new GradientPaint(cx-r,cy-r,new Color(75,55,190),cx+r,cy+r,new Color(25,15,90)));
                g.fillOval(cx-r,cy-r,r*2,r*2);
                g.setColor(new Color(255,255,255,15));
                for(int rr=r-10;rr>r/3+5;rr-=12) g.drawOval(cx-rr,cy-rr,rr*2,rr*2);
                g.setColor(new Color(12,13,24)); g.fillOval(cx-r/3,cy-r/3,r/3*2,r/3*2);
                g.setColor(ACCENTB); g.fillOval(cx-5,cy-5,10,10);
                g.setColor(new Color(255,255,255,130)); g.setFont(new Font("SansSerif",Font.BOLD,32));
                FontMetrics fm=g.getFontMetrics(); g.drawString("♫",cx-fm.stringWidth("♫")/2,cy+fm.getAscent()/2-4);
                g.dispose();
            }
        };
        npArt.setOpaque(false); npArt.setPreferredSize(new Dimension(190,190)); npArt.setMaximumSize(new Dimension(210,210)); npArt.setAlignmentX(0.5f);
        JLabel npTitle=new JLabel(song.getTitle()); npTitle.setFont(new Font("SansSerif",Font.BOLD,21)); npTitle.setForeground(TPRI); npTitle.setAlignmentX(0.5f); npTitle.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel npArtist=new JLabel(song.getArtist()); npArtist.setFont(new Font("SansSerif",Font.PLAIN,14)); npArtist.setForeground(TSEC); npArtist.setAlignmentX(0.5f); npArtist.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel npAlbum=new JLabel(song.getAlbum()); npAlbum.setFont(new Font("SansSerif",Font.ITALIC,12)); npAlbum.setForeground(new Color(115,115,165)); npAlbum.setAlignmentX(0.5f); npAlbum.setHorizontalAlignment(SwingConstants.CENTER);
        JSlider npProg=new JSlider(0,1000,0); npProg.setOpaque(false); npProg.setForeground(ACCENTB); npProg.setBackground(BG);
        npProg.setMaximumSize(new Dimension(360,28)); npProg.setAlignmentX(0.5f);
        JLabel eLbl=new JLabel("0:00"); eLbl.setFont(new Font("SansSerif",Font.PLAIN,11)); eLbl.setForeground(TSEC);
        JLabel tLbl=new JLabel(song.getDuration()); tLbl.setFont(new Font("SansSerif",Font.PLAIN,11)); tLbl.setForeground(TSEC);
        JPanel timeRow=new JPanel(new BorderLayout()); timeRow.setOpaque(false); timeRow.setMaximumSize(new Dimension(360,18)); timeRow.setAlignmentX(0.5f);
        timeRow.add(eLbl,BorderLayout.WEST); timeRow.add(tLbl,BorderLayout.EAST);
        npProg.addChangeListener(e->{ if(npProg.getValueIsAdjusting()){ npElapsed=(int)(npProg.getValue()/1000.0*npTotalSec); eLbl.setText(sec2time(npElapsed)); } });
        JButton btnPrev=createRoundedButton("|<",CARD,FG); btnPrev.setPreferredSize(new Dimension(56,46)); btnPrev.setFont(new Font("SansSerif",Font.BOLD,14));
        JButton btnPlay=createRoundedButton("▶",ACCENT,FG); btnPlay.setPreferredSize(new Dimension(62,62)); btnPlay.setFont(new Font("SansSerif",Font.BOLD,20));
        JButton btnNext=createRoundedButton(">|",CARD,FG); btnNext.setPreferredSize(new Dimension(56,46)); btnNext.setFont(new Font("SansSerif",Font.BOLD,14));
        JPanel ctl=new JPanel(new FlowLayout(FlowLayout.CENTER,18,6)); ctl.setOpaque(false); ctl.setMaximumSize(new Dimension(360,70)); ctl.setAlignmentX(0.5f);
        ctl.add(btnPrev); ctl.add(btnPlay); ctl.add(btnNext);
        JSlider vol=new JSlider(0,100,75); vol.setOpaque(false); vol.setPreferredSize(new Dimension(220,22));
        vol.addChangeListener(e -> audio.setVolume(vol.getValue()/100f));
        JLabel vi=new JLabel("🔊"); vi.setFont(new Font("SansSerif",Font.PLAIN,14)); vi.setForeground(TSEC);
        JPanel volRow=new JPanel(new FlowLayout(FlowLayout.CENTER,8,0)); volRow.setOpaque(false); volRow.setMaximumSize(new Dimension(320,30)); volRow.setAlignmentX(0.5f);
        volRow.add(vi); volRow.add(vol);
        center.add(npArt); center.add(Box.createVerticalStrut(14));
        center.add(npTitle); center.add(Box.createVerticalStrut(4));
        center.add(npArtist); center.add(Box.createVerticalStrut(2));
        center.add(npAlbum); center.add(Box.createVerticalStrut(16));
        center.add(npProg); center.add(Box.createVerticalStrut(2));
        center.add(timeRow); center.add(Box.createVerticalStrut(6));
        center.add(ctl); center.add(Box.createVerticalStrut(8)); center.add(volRow);
        f.add(center,BorderLayout.CENTER); f.revalidate(); f.repaint();
        audio.play(song.getFreq()); isSongPlaying=true; btnPlay.setText("⏸");
        npArtTimer=new javax.swing.Timer(35,e->{ if(isSongPlaying){aah[0]=(aah[0]+1.2f)%360f; npArt.repaint();} });
        npArtTimer.start();
        npProgressTimer=new javax.swing.Timer(1000,e->{
            if(!isSongPlaying) return;
            npElapsed++;
            if(npElapsed>=npTotalSec){
                npElapsed=0; int next=(currentSongIdx+1)%library.size();
                if(npProgressTimer!=null){npProgressTimer.stop();npProgressTimer=null;}
                if(npArtTimer!=null){npArtTimer.stop();npArtTimer=null;}
                showNowPlaying(f,cp,tl,userName,userEmail,next); return;
            }
            if(npTotalSec>0) npProg.setValue((int)(npElapsed*1000.0/npTotalSec));
            eLbl.setText(sec2time(npElapsed));
        });
        npProgressTimer.start();
        btnPlay.addActionListener(e->{
            if(isSongPlaying){audio.pause();isSongPlaying=false;btnPlay.setText("▶");if(npProgressTimer!=null)npProgressTimer.stop();}
            else{audio.resume(song.getFreq());isSongPlaying=true;btnPlay.setText("⏸");if(npProgressTimer!=null)npProgressTimer.start();}
        });
        btnNext.addActionListener(e->{
            if(npProgressTimer!=null){npProgressTimer.stop();npProgressTimer=null;}
            if(npArtTimer!=null){npArtTimer.stop();npArtTimer=null;}
            showNowPlaying(f,cp,tl,userName,userEmail,(currentSongIdx+1)%library.size());
        });
        btnPrev.addActionListener(e->{
            if(npProgressTimer!=null){npProgressTimer.stop();npProgressTimer=null;}
            if(npArtTimer!=null){npArtTimer.stop();npArtTimer=null;}
            showNowPlaying(f,cp,tl,userName,userEmail,(currentSongIdx-1+library.size())%library.size());
        });
    }

    // ==================== USER PROFILE ====================
    static void showUserProfile(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        f.getContentPane().removeAll(); f.setTitle("User Profile"); f.getContentPane().setBackground(BG);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(CARD); topBar.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));
        JButton backBtn=createRoundedButton("← Back",CARD,FG), logoutBtn=createIconButton("/icons/logout.png","Logout");
        topBar.add(backBtn,BorderLayout.WEST); topBar.add(logoutBtn,BorderLayout.EAST);
        JPanel content=darkPanel(); content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
        JLabel heading=new JLabel("My Profile"); heading.setFont(new Font("Arial",Font.BOLD,24)); heading.setForeground(FG); heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel avatar=new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT); g2.fillOval(0,0,100,100); g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,40));
                FontMetrics fm=g2.getFontMetrics(); String lt=userName.substring(0,1).toUpperCase();
                g2.drawString(lt,(100-fm.stringWidth(lt))/2,65); g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(100,100)); avatar.setMaximumSize(new Dimension(100,100));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT); avatar.setOpaque(false);
        JLabel nameL=new JLabel(userName); nameL.setFont(new Font("Arial",Font.BOLD,20)); nameL.setForeground(FG); nameL.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emailL=new JLabel(userEmail); emailL.setFont(new Font("Arial",Font.PLAIN,14)); emailL.setForeground(SUBTEXT); emailL.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel info=new JPanel(new GridLayout(2,2,15,15)); info.setOpaque(false); info.setMaximumSize(new Dimension(380,160));
        info.add(createInfoCard("Songs",library.size()+" Tracks"));
        info.add(createInfoCard("Playlists",currentUserPlaylists.size()+" Playlists"));
        info.add(createInfoCard("Email",userEmail));
        info.add(createInfoCard("Username",userName));
        JButton logoutButton=createRoundedButton("Logout",ACCENT,FG); logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT); logoutButton.setMaximumSize(new Dimension(280,50));
        content.add(heading); content.add(Box.createVerticalStrut(20)); content.add(avatar); content.add(Box.createVerticalStrut(15));
        content.add(nameL); content.add(emailL); content.add(Box.createVerticalStrut(30));
        content.add(info); content.add(Box.createVerticalStrut(40)); content.add(logoutButton);
        f.add(topBar,BorderLayout.NORTH); f.add(content,BorderLayout.CENTER); f.revalidate(); f.repaint();
        backBtn.addActionListener(ev -> showDashboard(f,cp,tl,userName,userEmail));
        logoutBtn.addActionListener(ev -> { audio.stop(); isSongPlaying=false; showOptionScreen(f,cp,tl); });
        logoutButton.addActionListener(ev -> { audio.stop(); isSongPlaying=false; showOptionScreen(f,cp,tl); });
    }

    // ==================== ADMIN LOGIN ====================
    static void showAdminLogin(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        f.getContentPane().removeAll(); f.setTitle("Admin Login"); f.getContentPane().setBackground(BG);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(BG); topBar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JButton back=new JButton("←"); back.setFont(new Font("Arial",Font.BOLD,20)); back.setForeground(FG);
        back.setBackground(CARD); back.setFocusPainted(false); back.setBorderPainted(false); back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        topBar.add(back,BorderLayout.WEST);
        JPanel form=darkPanel(); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS)); form.setBorder(BorderFactory.createEmptyBorder(50,60,50,60));
        JLabel t1=new JLabel("Admin Login",SwingConstants.CENTER); t1.setFont(new Font("Arial",Font.BOLD,26)); t1.setForeground(ACCENT); t1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel t2=new JLabel("Restricted access — authorized admins only",SwingConstants.CENTER); t2.setFont(new Font("Arial",Font.PLAIN,14)); t2.setForeground(SUBTEXT); t2.setAlignmentX(Component.CENTER_ALIGNMENT);
        JTextField emailF=createPlaceholderField("Admin Email"); emailF.setMaximumSize(new Dimension(350,55)); emailF.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPasswordField passF=createPlaceholderPassword("Password"); passF.setMaximumSize(new Dimension(350,55)); passF.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton loginBtn=createRoundedButton("Log In",ACCENT,FG); loginBtn.setMaximumSize(new Dimension(350,55)); loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(t1); form.add(Box.createVerticalStrut(10)); form.add(t2); form.add(Box.createVerticalStrut(30));
        form.add(emailF); form.add(Box.createVerticalStrut(15)); form.add(passF); form.add(Box.createVerticalStrut(25)); form.add(loginBtn);
        f.add(topBar,BorderLayout.NORTH); f.add(form,BorderLayout.CENTER); f.revalidate(); f.repaint();
        back.addActionListener(ev -> showDashboard(f,cp,tl,userName,userEmail));
        loginBtn.addActionListener(ev -> {
            String email=emailF.getText(), pass=new String(passF.getPassword());
            if(email.equals("admin@uanplayer.com")&&pass.equals("admin123")){
                JOptionPane.showMessageDialog(f,"Admin login successful!");
                showAdminDashboard(f,cp,tl,userName,userEmail);
            } else JOptionPane.showMessageDialog(f,"Invalid admin credentials!");
        });
    }

    // ==================== ADMIN DASHBOARD ====================
    static void showAdminDashboard(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        f.getContentPane().removeAll(); f.setTitle("Admin Dashboard"); f.getContentPane().setBackground(BG);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(new Color(40,10,10)); topBar.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));
        JLabel title=new JLabel("Admin Dashboard",SwingConstants.CENTER); title.setFont(new Font("Arial",Font.BOLD,18)); title.setForeground(FG);
        JButton backBtn=createRoundedButton("← User Dashboard",CARD,FG); backBtn.setPreferredSize(new Dimension(160,40));
        topBar.add(backBtn,BorderLayout.WEST); topBar.add(title,BorderLayout.CENTER);
        JPanel dash=darkPanel(); dash.setLayout(new BoxLayout(dash,BoxLayout.Y_AXIS)); dash.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        String[][] items={{"Registered Users","View and manage users"},{"Songs","Manage songs"},{"Playlists","View all user playlists"},{"Admin Profile","View admin profile"}};
        for(String[] item:items){
            JPanel card=new JPanel(new BorderLayout()){
                protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20); g2.dispose();
                }
            };
            card.setOpaque(false); card.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE,70)); card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JPanel left=new JPanel(); left.setOpaque(false); left.setLayout(new BoxLayout(left,BoxLayout.Y_AXIS));
            JLabel nl=new JLabel(item[0]); nl.setFont(new Font("Arial",Font.BOLD,15)); nl.setForeground(FG);
            JLabel dl=new JLabel(item[1]); dl.setFont(new Font("Arial",Font.PLAIN,12)); dl.setForeground(SUBTEXT);
            left.add(nl); left.add(dl);
            JLabel arrow=new JLabel("  >"); arrow.setFont(new Font("Arial",Font.BOLD,20)); arrow.setForeground(ACCENT);
            card.add(left,BorderLayout.WEST); card.add(arrow,BorderLayout.EAST);
            card.addMouseListener(new MouseAdapter(){
                public void mouseClicked(MouseEvent e){
                    switch(item[0]){
                        case "Registered Users": showRegisteredUsers(f,cp,tl); break;
                        case "Songs":            showSongsPanel(f,cp,tl); break;
                        case "Playlists":        showAdminPlaylistPanel(f,cp,tl); break;  // ← updated
                        case "Admin Profile":    showAdminProfile(f,cp,tl); break;
                    }
                }
            });
            dash.add(card); dash.add(Box.createVerticalStrut(12));
        }
        JScrollPane scroll=new JScrollPane(dash); scroll.setBorder(null); scroll.getViewport().setBackground(BG);
        f.add(topBar,BorderLayout.NORTH); f.add(scroll,BorderLayout.CENTER); f.revalidate(); f.repaint();
        backBtn.addActionListener(ev -> showDashboard(f,cp,tl,userName,userEmail));
    }

    // ==================== ADMIN – VIEW ALL PLAYLISTS ====================
  
    static void showAdminPlaylistPanel(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("All Playlists (Admin)"); f.getContentPane().setBackground(BG);

        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(BG); topBar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JButton backBtn=new JButton("←"); backBtn.setFont(new Font("Arial",Font.BOLD,20)); backBtn.setForeground(FG);
        backBtn.setBackground(CARD); backBtn.setFocusPainted(false); backBtn.setBorderPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        topBar.add(backBtn,BorderLayout.WEST);
        JLabel titleL=new JLabel("All User Playlists",SwingConstants.CENTER);
        titleL.setFont(new Font("Arial",Font.BOLD,20)); titleL.setForeground(FG);
        topBar.add(titleL,BorderLayout.CENTER);

        JPanel panel=darkPanel(); panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        // Load every user's playlists
        ArrayList<UserPlaylist> allPlaylists = PlaylistFileManager.loadAllPlaylists();

        if(allPlaylists.isEmpty()){
            JLabel empty=new JLabel("No playlists found across all users.");
            empty.setForeground(SUBTEXT); empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(empty);
        } else {
            Color[] colors={new Color(50,50,200),new Color(40,120,80),new Color(140,60,20),new Color(180,50,150),new Color(20,150,180)};
            for(int i=0;i<allPlaylists.size();i++){
                UserPlaylist pl=allPlaylists.get(i); final int idx=i;

                JPanel row=new JPanel(new BorderLayout()){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15); g2.dispose();
                    }
                };
                row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,70));
                row.setBorder(BorderFactory.createEmptyBorder(10,15,10,15)); row.setAlignmentX(Component.LEFT_ALIGNMENT);

                // Colour dot showing playlist
                JPanel dot=new JPanel(){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(colors[idx%colors.length]); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                        g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,14));
                        FontMetrics fm=g2.getFontMetrics(); String init=pl.getName().substring(0,1).toUpperCase();
                        g2.drawString(init,(getWidth()-fm.stringWidth(init))/2,(getHeight()+fm.getAscent())/2-2);
                        g2.dispose();
                    }
                };
                dot.setOpaque(false); dot.setPreferredSize(new Dimension(44,44));

                JPanel info=new JPanel(); info.setOpaque(false); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
                JLabel pnL=new JLabel(pl.getName()); pnL.setFont(new Font("Arial",Font.BOLD,13)); pnL.setForeground(FG);
                JLabel detL=new JLabel("Owner: "+pl.getOwnerEmail()+" | "+pl.getSongs().size()+" songs | "+pl.getTotalDuration());
                detL.setFont(new Font("Arial",Font.PLAIN,11)); detL.setForeground(SUBTEXT);
                info.add(pnL); info.add(detL);

                // Delete button – removes this playlist from the owner's file
                JButton delBtn=createRoundedButton("Delete",new Color(220,50,50),FG);
                delBtn.setPreferredSize(new Dimension(80,34));
                delBtn.addActionListener(ev -> {
                    int confirm=JOptionPane.showConfirmDialog(f,"Delete playlist '"+pl.getName()+"'?","Confirm",JOptionPane.YES_NO_OPTION);
                    if(confirm==JOptionPane.YES_OPTION){
                        // Reload, remove, save
                        ArrayList<UserPlaylist> ownerPls=PlaylistFileManager.loadPlaylists(pl.getOwnerEmail());
                        ownerPls.removeIf(p -> p.getName().equals(pl.getName())&&p.getOwnerEmail().equals(pl.getOwnerEmail()));
                        PlaylistFileManager.savePlaylists(pl.getOwnerEmail(),ownerPls);
                        showAdminPlaylistPanel(f,cp,tl); // refresh
                    }
                });

                row.add(dot,BorderLayout.WEST);
                row.add(info,BorderLayout.CENTER);
                row.add(delBtn,BorderLayout.EAST);
                panel.add(row); panel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scroll=new JScrollPane(panel); scroll.setBorder(null); scroll.getViewport().setBackground(BG);
        f.add(topBar,BorderLayout.NORTH); f.add(scroll,BorderLayout.CENTER); f.revalidate(); f.repaint();
        backBtn.addActionListener(ev -> showAdminDashboard(f,cp,tl,loggedInUserName,loggedInUserEmail));
    }

    // ==================== ADMIN – other panels ====================
    static void showAdminProfile(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("Admin Profile"); f.getContentPane().setBackground(BG);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(BG); topBar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JButton back=new JButton("←"); back.setFont(new Font("Arial",Font.BOLD,20)); back.setForeground(FG);
        back.setBackground(CARD); back.setFocusPainted(false); back.setBorderPainted(false);
        topBar.add(back,BorderLayout.WEST);
        JPanel panel=darkPanel(); panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS)); panel.setBorder(BorderFactory.createEmptyBorder(40,40,30,40));
        JPanel avatar=new JPanel(){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(150,20,20)); g2.fillOval(0,0,80,80); g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,32)); g2.drawString("A",27,55); g2.dispose();
            }
        };
        avatar.setOpaque(false); avatar.setPreferredSize(new Dimension(80,80)); avatar.setMaximumSize(new Dimension(80,80)); avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel name=new JLabel("Admin",SwingConstants.CENTER); name.setFont(new Font("Arial",Font.BOLD,20)); name.setForeground(FG); name.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel email=new JLabel("admin@uanplayer.com",SwingConstants.CENTER); email.setFont(new Font("Arial",Font.PLAIN,13)); email.setForeground(SUBTEXT); email.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton logoutBtn=createRoundedButton("Logout",new Color(180,30,30),FG); logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,48)); logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(avatar); panel.add(Box.createVerticalStrut(15)); panel.add(name); panel.add(Box.createVerticalStrut(5));
        panel.add(email); panel.add(Box.createVerticalStrut(40)); panel.add(logoutBtn);
        f.add(topBar,BorderLayout.NORTH); f.add(panel,BorderLayout.CENTER); f.revalidate(); f.repaint();
        back.addActionListener(ev -> showAdminDashboard(f,cp,tl,loggedInUserName,loggedInUserEmail));
        logoutBtn.addActionListener(ev -> showDashboard(f,cp,tl,loggedInUserName,loggedInUserEmail));
    }

    static void showSongsPanel(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("Manage Songs"); f.getContentPane().setBackground(BG);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(BG); topBar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JButton back=new JButton("←"); back.setFont(new Font("Arial",Font.BOLD,20)); back.setForeground(FG);
        back.setBackground(CARD); back.setFocusPainted(false); back.setBorderPainted(false); back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        topBar.add(back,BorderLayout.WEST);
        JLabel titleL=new JLabel("Songs",SwingConstants.CENTER); titleL.setFont(new Font("Arial",Font.BOLD,20)); titleL.setForeground(FG); topBar.add(titleL,BorderLayout.CENTER);
        JPanel panel=darkPanel(); panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS)); panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        for(int i=0;i<library.size();i++){
            Song song=library.getSong(i); final int idx=i;
            JPanel row=new JPanel(new BorderLayout()); row.setBackground(CARD); row.setBorder(BorderFactory.createEmptyBorder(12,15,12,15));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE,55)); row.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel lbl=new JLabel((i+1)+". "+song.getTitle()+" — "+song.getArtist()); lbl.setForeground(FG);
            JButton rm=new JButton("Remove"); rm.setForeground(new Color(255,80,80)); rm.setBackground(CARD); rm.setBorderPainted(false); rm.setFocusPainted(false);
            rm.addActionListener(ev->{ library.removeSong(idx); try{library.saveToFile();}catch(IOException ex){ex.printStackTrace();} showSongsPanel(f,cp,tl); });
            row.add(lbl,BorderLayout.WEST); row.add(rm,BorderLayout.EAST);
            panel.add(row); panel.add(Box.createVerticalStrut(10));
        }
        JScrollPane scroll=new JScrollPane(panel); scroll.setBorder(null); scroll.getViewport().setBackground(BG);
        f.add(topBar,BorderLayout.NORTH); f.add(scroll,BorderLayout.CENTER); f.revalidate(); f.repaint();
        back.addActionListener(ev -> showAdminDashboard(f,cp,tl,loggedInUserName,loggedInUserEmail));
    }

    static void showRegisteredUsers(JFrame f, JPanel cp, JLabel tl) {
        f.getContentPane().removeAll(); f.setTitle("Registered Users"); f.getContentPane().setBackground(BG);
        JPanel panel=darkPanel(); panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS)); panel.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
        JLabel heading=new JLabel("Registered Users"); heading.setFont(new Font("Arial",Font.BOLD,22)); heading.setForeground(FG); heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(heading); panel.add(Box.createVerticalStrut(20));
        File usersFile=new File("users.txt"); boolean hasUsers=false;
        if(usersFile.exists()){
            try(BufferedReader br=new BufferedReader(new FileReader(usersFile))){
                String line;
                while((line=br.readLine())!=null){
                    line=line.trim(); if(line.isEmpty()) continue;
                    String[] parts=line.split(",");
                    if(parts.length>=3){
                        hasUsers=true;
                        JPanel card=new JPanel(new BorderLayout()){
                            protected void paintComponent(Graphics g){
                                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20); g2.dispose();
                            }
                        };
                        card.setOpaque(false); card.setBorder(BorderFactory.createEmptyBorder(12,15,12,15)); card.setMaximumSize(new Dimension(Integer.MAX_VALUE,70));
                        JPanel ip=new JPanel(); ip.setOpaque(false); ip.setLayout(new BoxLayout(ip,BoxLayout.Y_AXIS));
                        JLabel nl=new JLabel("👤 "+parts[0]); nl.setFont(new Font("Arial",Font.BOLD,14)); nl.setForeground(FG);
                        JLabel el=new JLabel("✉ "+parts[1]); el.setFont(new Font("Arial",Font.PLAIN,12)); el.setForeground(SUBTEXT);
                        ip.add(nl); ip.add(el);
                        JButton rm=createRoundedButton("Remove",new Color(220,50,50),FG); rm.setPreferredSize(new Dimension(90,35));
                        String etr=parts[1];
                        rm.addActionListener(ev->{ removeUser(etr); showRegisteredUsers(f,cp,tl); });
                        card.add(ip,BorderLayout.CENTER); card.add(rm,BorderLayout.EAST);
                        panel.add(card); panel.add(Box.createVerticalStrut(12));
                    }
                }
            }catch(IOException ex){ JLabel err=new JLabel("Error reading users file"); err.setForeground(Color.RED); panel.add(err); }
        }
        if(!hasUsers){ JLabel empty=new JLabel("No registered users found."); empty.setForeground(SUBTEXT); empty.setAlignmentX(Component.CENTER_ALIGNMENT); panel.add(empty); }
        JButton back=createRoundedButton("← Back to Admin",CARD,FG); back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(ev -> showAdminDashboard(f,cp,tl,loggedInUserName,loggedInUserEmail));
        panel.add(Box.createVerticalStrut(20)); panel.add(back);
        JScrollPane sp=new JScrollPane(panel); sp.setBorder(null); sp.getViewport().setBackground(BG);
        f.add(sp,BorderLayout.CENTER); f.revalidate(); f.repaint();
    }

    // ==================== PLAYLIST DASHBOARD ====================
    static void showPlaylistDashboard(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        f.getContentPane().removeAll(); f.setTitle("My Playlists"); f.getContentPane().setBackground(BG);
        currentUserPlaylists=PlaylistFileManager.loadPlaylists(userEmail);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(CARD); topBar.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));
        JButton backBtn=createRoundedButton("← Back",CARD,FG); backBtn.setPreferredSize(new Dimension(100,40));
        JLabel titleL=new JLabel("My Playlists"); titleL.setFont(new Font("Arial",Font.BOLD,18)); titleL.setForeground(FG);
        topBar.add(backBtn,BorderLayout.WEST); topBar.add(titleL,BorderLayout.CENTER);
        JPanel content=new JPanel(); content.setBackground(BG); content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JButton addBtn=createRoundedButton("+ New Playlist",ACCENT,FG); addBtn.setMaximumSize(new Dimension(200,50)); addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel listPanel=new JPanel(); listPanel.setBackground(BG); listPanel.setLayout(new BoxLayout(listPanel,BoxLayout.Y_AXIS)); listPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        if(currentUserPlaylists.isEmpty()){
            JLabel none=new JLabel("No playlists yet. Create your first playlist!"); none.setForeground(SUBTEXT); none.setAlignmentX(Component.CENTER_ALIGNMENT); listPanel.add(none);
        } else {
            Color[] pc={new Color(50,50,200),new Color(40,120,80),new Color(140,60,20),new Color(180,50,150),new Color(20,150,180)};
            for(int i=0;i<currentUserPlaylists.size();i++){
                final int index=i; UserPlaylist pl=currentUserPlaylists.get(i); final Color cc=pc[index%pc.length];
                JPanel card=new JPanel(new BorderLayout()){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),15,15); g2.dispose();
                    }
                };
                card.setOpaque(false); card.setMaximumSize(new Dimension(Integer.MAX_VALUE,80));
                card.setBorder(BorderFactory.createEmptyBorder(10,10,10,10)); card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                JPanel thumb=new JPanel(){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(cc); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                        g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,14));
                        FontMetrics fm=g2.getFontMetrics(); String init=pl.getName().substring(0,1).toUpperCase();
                        g2.drawString(init,(getWidth()-fm.stringWidth(init))/2,(getHeight()+fm.getAscent())/2); g2.dispose();
                    }
                };
                thumb.setPreferredSize(new Dimension(50,50));
                JPanel info=new JPanel(); info.setOpaque(false); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
                JLabel nl=new JLabel(pl.getName()); nl.setFont(new Font("Arial",Font.BOLD,14)); nl.setForeground(FG);
                JLabel dl=new JLabel(pl.getSongs().size()+" songs • "+pl.getTotalDuration()); dl.setFont(new Font("Arial",Font.PLAIN,11)); dl.setForeground(SUBTEXT);
                info.add(nl); info.add(dl);
                JButton playBtn=new JButton("▶"){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ACCENT); g2.fillOval(0,0,getWidth(),getHeight()); super.paintComponent(g); g2.dispose();
                    }
                };
                playBtn.setPreferredSize(new Dimension(30,30)); playBtn.setForeground(FG); playBtn.setOpaque(false);
                playBtn.setContentAreaFilled(false); playBtn.setBorderPainted(false); playBtn.setFocusPainted(false); playBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                JButton delBtn=new JButton("✕"){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(220,50,50)); g2.fillOval(0,0,getWidth(),getHeight()); super.paintComponent(g); g2.dispose();
                    }
                };
                delBtn.setPreferredSize(new Dimension(30,30)); delBtn.setForeground(FG); delBtn.setOpaque(false);
                delBtn.setContentAreaFilled(false); delBtn.setBorderPainted(false); delBtn.setFocusPainted(false); delBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                JPanel bp=new JPanel(new FlowLayout(FlowLayout.CENTER,5,0)); bp.setOpaque(false); bp.add(playBtn); bp.add(delBtn);
                card.add(thumb,BorderLayout.WEST); card.add(info,BorderLayout.CENTER); card.add(bp,BorderLayout.EAST);
                card.addMouseListener(new MouseAdapter(){
                    public void mouseClicked(MouseEvent e){ currentPlaylistIndex=index; showPlaylistDetailScreen(f,cp,tl,userName,userEmail); }
                });
                playBtn.addActionListener(ev->{ if(!pl.getSongs().isEmpty()){ currentPlaylistIndex=index; currentSongInPlaylistIndex=0; playPlaylistSong(f,cp,tl,userName,userEmail,0); } });
                delBtn.addActionListener(ev->{
                    if(JOptionPane.showConfirmDialog(f,"Delete playlist '"+pl.getName()+"'?","Confirm Delete",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                        currentUserPlaylists.remove(index);
                        PlaylistFileManager.savePlaylists(userEmail,currentUserPlaylists); // ← save to file
                        showPlaylistDashboard(f,cp,tl,userName,userEmail);
                    }
                });
                listPanel.add(card); listPanel.add(Box.createVerticalStrut(10));
            }
        }
        addBtn.addActionListener(e->{
            String name=JOptionPane.showInputDialog(f,"Enter playlist name:");
            if(name!=null&&!name.trim().isEmpty()){
                currentUserPlaylists.add(new UserPlaylist(name.trim(),userEmail));
                PlaylistFileManager.savePlaylists(userEmail,currentUserPlaylists); // ← save to file
                showPlaylistDashboard(f,cp,tl,userName,userEmail);
            }
        });
        JScrollPane sp=new JScrollPane(listPanel); sp.setBorder(null); sp.getViewport().setBackground(BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        content.add(addBtn); content.add(Box.createVerticalStrut(20)); content.add(sp);
        f.add(topBar,BorderLayout.NORTH); f.add(content,BorderLayout.CENTER);
        f.add(buildBottomNav(f,cp,tl,userName,userEmail,"Playlists"),BorderLayout.SOUTH);
        f.revalidate(); f.repaint();
        backBtn.addActionListener(ev -> showDashboard(f,cp,tl,userName,userEmail));
    }

    // ==================== PLAYLIST DETAIL SCREEN ====================
    static void showPlaylistDetailScreen(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail) {
        if(currentPlaylistIndex<0||currentPlaylistIndex>=currentUserPlaylists.size()){
            showPlaylistDashboard(f,cp,tl,userName,userEmail); return;
        }
        UserPlaylist playlist=currentUserPlaylists.get(currentPlaylistIndex);
        f.getContentPane().removeAll(); f.setTitle(playlist.getName()); f.getContentPane().setBackground(BG);
        JPanel topBar=new JPanel(new BorderLayout()); topBar.setBackground(CARD); topBar.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));
        JButton backBtn=createRoundedButton("← Back",CARD,FG); backBtn.setPreferredSize(new Dimension(100,40));
        JLabel titleL=new JLabel(playlist.getName()); titleL.setFont(new Font("Arial",Font.BOLD,18)); titleL.setForeground(FG);
        topBar.add(backBtn,BorderLayout.WEST); topBar.add(titleL,BorderLayout.CENTER);
        JPanel content=new JPanel(); content.setBackground(BG); content.setLayout(new BoxLayout(content,BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JPanel infoP=new JPanel(); infoP.setBackground(CARD); infoP.setLayout(new BoxLayout(infoP,BoxLayout.Y_AXIS));
        infoP.setBorder(BorderFactory.createEmptyBorder(15,15,15,15)); infoP.setMaximumSize(new Dimension(Integer.MAX_VALUE,100));
        JLabel sc=new JLabel(playlist.getSongs().size()+" songs"); sc.setFont(new Font("Arial",Font.BOLD,14)); sc.setForeground(FG);
        JLabel td=new JLabel("Total Duration: "+playlist.getTotalDuration()); td.setFont(new Font("Arial",Font.PLAIN,12)); td.setForeground(SUBTEXT);
        infoP.add(sc); infoP.add(td);
        JButton addSongBtn=createRoundedButton("+ Add Song from Library",ACCENT,FG);
        addSongBtn.setMaximumSize(new Dimension(300,45)); addSongBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel songList=new JPanel(); songList.setBackground(BG); songList.setLayout(new BoxLayout(songList,BoxLayout.Y_AXIS)); songList.setAlignmentX(Component.LEFT_ALIGNMENT);
        if(playlist.getSongs().isEmpty()){
            JLabel ns=new JLabel("No songs in this playlist yet."); ns.setForeground(SUBTEXT); ns.setAlignmentX(Component.CENTER_ALIGNMENT); songList.add(ns);
        } else {
            for(int i=0;i<playlist.getSongs().size();i++){
                final int si=i; SongForPlaylist song=playlist.getSongs().get(i);
                JPanel row=new JPanel(new BorderLayout()){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10); g2.dispose();
                    }
                };
                row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,60));
                row.setBorder(BorderFactory.createEmptyBorder(8,8,8,8)); row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                JPanel thumb=new JPanel(){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ACCENT); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                        g2.setColor(FG); g2.setFont(new Font("Arial",Font.BOLD,14)); g2.drawString("♪",8,18); g2.dispose();
                    }
                };
                thumb.setPreferredSize(new Dimension(40,40));
                JPanel si2=new JPanel(); si2.setOpaque(false); si2.setLayout(new BoxLayout(si2,BoxLayout.Y_AXIS));
                JLabel tl2=new JLabel(song.getTitle()); tl2.setFont(new Font("Arial",Font.BOLD,13)); tl2.setForeground(FG);
                JLabel al=new JLabel(song.getArtist()+" • "+song.getFormattedDuration()); al.setFont(new Font("Arial",Font.PLAIN,11)); al.setForeground(SUBTEXT);
                si2.add(tl2); si2.add(al);
                JButton playBtn=new JButton("▶"){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ACCENT); g2.fillOval(0,0,getWidth(),getHeight()); super.paintComponent(g); g2.dispose();
                    }
                };
                playBtn.setPreferredSize(new Dimension(30,30)); playBtn.setForeground(FG); playBtn.setOpaque(false);
                playBtn.setContentAreaFilled(false); playBtn.setBorderPainted(false); playBtn.setFocusPainted(false);
                JButton rmBtn=new JButton("✕"){
                    protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(220,50,50)); g2.fillOval(0,0,getWidth(),getHeight()); super.paintComponent(g); g2.dispose();
                    }
                };
                rmBtn.setPreferredSize(new Dimension(30,30)); rmBtn.setForeground(FG); rmBtn.setOpaque(false);
                rmBtn.setContentAreaFilled(false); rmBtn.setBorderPainted(false); rmBtn.setFocusPainted(false);
                JPanel bp=new JPanel(new FlowLayout(FlowLayout.CENTER,5,0)); bp.setOpaque(false); bp.add(playBtn); bp.add(rmBtn);
                row.add(thumb,BorderLayout.WEST); row.add(si2,BorderLayout.CENTER); row.add(bp,BorderLayout.EAST);
                playBtn.addActionListener(ev->{ currentSongInPlaylistIndex=si; playPlaylistSong(f,cp,tl,userName,userEmail,si); });
                rmBtn.addActionListener(ev->{
                    int c=JOptionPane.showConfirmDialog(f,"Remove '"+song.getTitle()+"' from playlist?","Confirm Remove",JOptionPane.YES_NO_OPTION);
                    if(c==JOptionPane.YES_OPTION){
                        playlist.removeSong(si);
                        PlaylistFileManager.savePlaylists(userEmail,currentUserPlaylists); // ← save to file
                        showPlaylistDetailScreen(f,cp,tl,userName,userEmail);
                    }
                });
                row.addMouseListener(new MouseAdapter(){
                    public void mouseClicked(MouseEvent e){ currentSongInPlaylistIndex=si; playPlaylistSong(f,cp,tl,userName,userEmail,si); }
                });
                songList.add(row); songList.add(Box.createVerticalStrut(5));
            }
        }
        addSongBtn.addActionListener(e -> showSongSelectionDialog(f,userName,userEmail));
        JScrollPane sp=new JScrollPane(songList); sp.setBorder(null); sp.getViewport().setBackground(BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        content.add(infoP); content.add(Box.createVerticalStrut(15)); content.add(addSongBtn); content.add(Box.createVerticalStrut(15)); content.add(sp);
        f.add(topBar,BorderLayout.NORTH); f.add(content,BorderLayout.CENTER);
        f.add(buildBottomNav(f,cp,tl,userName,userEmail,"Playlists"),BorderLayout.SOUTH);
        f.revalidate(); f.repaint();
        backBtn.addActionListener(ev -> showPlaylistDashboard(f,cp,tl,userName,userEmail));
    }

    // ==================== SONG SELECTION DIALOG ====================
    static void showSongSelectionDialog(JFrame f, String userName, String userEmail) {
        if(currentPlaylistIndex<0||currentPlaylistIndex>=currentUserPlaylists.size()) return;
        UserPlaylist playlist=currentUserPlaylists.get(currentPlaylistIndex);
        JDialog dialog=new JDialog(f,"Add Song to Playlist",true);
        dialog.setSize(400,500); dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG); dialog.setLocationRelativeTo(f);
        JPanel tp=new JPanel(); tp.setBackground(CARD); tp.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JLabel tl2=new JLabel("Select a song to add to '"+playlist.getName()+"'"); tl2.setForeground(FG); tl2.setFont(new Font("Arial",Font.BOLD,14));
        tp.add(tl2); dialog.add(tp,BorderLayout.NORTH);
        JPanel slp=new JPanel(); slp.setBackground(BG); slp.setLayout(new BoxLayout(slp,BoxLayout.Y_AXIS));
        slp.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JScrollPane sp=new JScrollPane(slp); sp.setBorder(null); sp.getViewport().setBackground(BG);
        for(int i=0;i<library.size();i++){
            final Song song=library.getSong(i);
            JPanel row=new JPanel(new BorderLayout()){
                protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10); g2.dispose();
                }
            };
            row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));
            row.setBorder(BorderFactory.createEmptyBorder(8,8,8,8)); row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JPanel si=new JPanel(); si.setOpaque(false); si.setLayout(new BoxLayout(si,BoxLayout.Y_AXIS));
            JLabel tl3=new JLabel(song.getTitle()); tl3.setFont(new Font("Arial",Font.BOLD,13)); tl3.setForeground(FG);
            JLabel al=new JLabel(song.getArtist()+" • "+song.getDuration()); al.setFont(new Font("Arial",Font.PLAIN,11)); al.setForeground(SUBTEXT);
            si.add(tl3); si.add(al);
            JButton addBtn=createRoundedButton("+ Add",ACCENT,FG); addBtn.setPreferredSize(new Dimension(70,30));
            row.add(si,BorderLayout.CENTER); row.add(addBtn,BorderLayout.EAST);
            ActionListener addAction=ev->{
                playlist.addSong(convertToPlaylistSong(song));
                PlaylistFileManager.savePlaylists(userEmail,currentUserPlaylists); // ← save to file
                dialog.dispose();
                JOptionPane.showMessageDialog(f,"Song added to playlist!");
            };
            addBtn.addActionListener(addAction);
            row.addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){ addAction.actionPerformed(null); } });
            slp.add(row); slp.add(Box.createVerticalStrut(5));
        }
        dialog.add(sp,BorderLayout.CENTER);
        JButton closeBtn=createRoundedButton("Close",CARD,FG); closeBtn.setPreferredSize(new Dimension(100,40));
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel bp=new JPanel(new FlowLayout(FlowLayout.RIGHT)); bp.setBackground(BG);
        bp.setBorder(BorderFactory.createEmptyBorder(10,10,10,10)); bp.add(closeBtn);
        dialog.add(bp,BorderLayout.SOUTH); dialog.setVisible(true);
    }

    // ==================== PLAY PLAYLIST SONG ====================
    static void playPlaylistSong(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail, int songIndex) {
        if(currentPlaylistIndex<0||currentPlaylistIndex>=currentUserPlaylists.size()) return;
        UserPlaylist playlist=currentUserPlaylists.get(currentPlaylistIndex);
        if(songIndex<0||songIndex>=playlist.getSongs().size()) return;
        audio.stop(); isSongPlaying=false;
        if(npProgressTimer!=null){npProgressTimer.stop();npProgressTimer=null;}
        if(npArtTimer!=null){npArtTimer.stop();npArtTimer=null;}
        SongForPlaylist ps=playlist.getSongs().get(songIndex);
        currentSongInPlaylistIndex=songIndex; isPlaylistPlaying=true;
        int libIdx=-1;
        for(int i=0;i<library.size();i++){
            Song s=library.getSong(i);
            if(s.getTitle().equals(ps.getTitle())&&s.getArtist().equals(ps.getArtist())){ libIdx=i; break; }
        }
        if(libIdx>=0){
            showNowPlaying(f,cp,tl,userName,userEmail,libIdx);
        } else {
            String dur=String.format("%d:%02d",ps.getDuration()/60,ps.getDuration()%60);
            library.addSong(new Song(ps.getTitle(),ps.getArtist(),"Various",dur,440f));
            showNowPlaying(f,cp,tl,userName,userEmail,library.size()-1);
        }
    }

    // ==================== BOTTOM NAV ====================
    static JPanel buildBottomNav(JFrame f, JPanel cp, JLabel tl, String userName, String userEmail, String active) {
        JPanel nav=new JPanel(new GridLayout(1,5)){
            protected void paintComponent(Graphics g){ g.setColor(CARD); g.fillRect(0,0,getWidth(),getHeight()); }
        };
        nav.setPreferredSize(new Dimension(400,60)); nav.setBorder(BorderFactory.createEmptyBorder(5,0,5,0));
        for(String label:new String[]{"Home","Library","Playlists","Profile","Admin"}){
            final boolean isActive=label.equals(active);
            JPanel item=new JPanel(); item.setOpaque(false); item.setLayout(new BoxLayout(item,BoxLayout.Y_AXIS));
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel iconL=new JLabel(label,SwingConstants.CENTER); iconL.setFont(new Font("Arial",Font.BOLD,11));
            iconL.setForeground(isActive?ACCENT:SUBTEXT); iconL.setAlignmentX(Component.CENTER_ALIGNMENT);
            JPanel ul=new JPanel(); ul.setMaximumSize(new Dimension(30,3)); ul.setPreferredSize(new Dimension(30,3));
            ul.setBackground(isActive?ACCENT:new Color(0,0,0,0)); ul.setAlignmentX(Component.CENTER_ALIGNMENT);
            item.add(Box.createVerticalGlue()); item.add(iconL); item.add(Box.createVerticalStrut(4)); item.add(ul); item.add(Box.createVerticalGlue());
            item.addMouseListener(new MouseAdapter(){
                public void mouseClicked(MouseEvent e){
                    switch(label){
                        case "Home":      showDashboard(f,cp,tl,userName,userEmail); break;
                        case "Library":   showLibraryScreen(f,cp,tl,userName,userEmail); break;
                        case "Playlists": showPlaylistDashboard(f,cp,tl,userName,userEmail); break;
                        case "Profile":   showUserProfile(f,cp,tl,userName,userEmail); break;
                        case "Admin":     showAdminLogin(f,cp,tl,userName,userEmail); break;
                    }
                }
                public void mouseEntered(MouseEvent e){ iconL.setForeground(ACCENT); ul.setBackground(ACCENT); }
                public void mouseExited(MouseEvent e){ iconL.setForeground(isActive?ACCENT:SUBTEXT); ul.setBackground(isActive?ACCENT:new Color(0,0,0,0)); }
            });
            nav.add(item);
        }
        return nav;
    }

    // ==================== SHARED HELPERS ====================
    static void removeUser(String email) {
        File uf=new File("users.txt"); if(!uf.exists()) return;
        try {
            java.util.List<String> lines=new java.util.ArrayList<>();
            try(BufferedReader br=new BufferedReader(new FileReader(uf))){
                String line; while((line=br.readLine())!=null){ String[] p=line.split(","); if(p.length>=2&&!p[1].equals(email)) lines.add(line); }
            }
            try(FileWriter fw=new FileWriter(uf,false)){ for(String l:lines) fw.write(l+"\n"); }
        }catch(IOException ex){ ex.printStackTrace(); }
    }

    static JButton createRoundedButton(String text, Color bg, Color fg) {
        JButton b=new JButton(text){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillRoundRect(0,0,getWidth(),getHeight(),40,40);
                super.paintComponent(g); g2.dispose();
            }
        };
        b.setBackground(bg); b.setForeground(fg); b.setOpaque(false);
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setFont(new Font("Arial",Font.BOLD,14)); return b;
    }

    static JButton createIconButton(String iconPath, String tooltip) {
        java.net.URL u=MusicPlayer.class.getResource(iconPath);
        JButton b; if(u!=null) b=new JButton(new ImageIcon(new ImageIcon(u).getImage().getScaledInstance(28,28,Image.SCALE_SMOOTH)));
        else b=new JButton("↩");
        b.setToolTipText(tooltip); b.setBackground(CARD); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }

    static JTextField createPlaceholderField(String ph) {
        JTextField f=new JTextField(ph){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG); g2.fillRoundRect(0,0,getWidth(),getHeight(),25,25);
                super.paintComponent(g); g2.dispose();
            }
        };
        f.setMaximumSize(new Dimension(350,55)); f.setFont(new Font("Arial",Font.PLAIN,16));
        f.setForeground(SUBTEXT); f.setBackground(FIELD_BG); f.setCaretColor(FG);
        f.setBorder(BorderFactory.createEmptyBorder(10,15,10,15)); f.setOpaque(false);
        f.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){ if(f.getText().equals(ph)){f.setText("");f.setForeground(FG);} }
            public void focusLost(FocusEvent e){ if(f.getText().isEmpty()){f.setText(ph);f.setForeground(SUBTEXT);} }
        });
        return f;
    }

    static JPasswordField createPlaceholderPassword(String ph) {
        JPasswordField f=new JPasswordField(ph){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG); g2.fillRoundRect(0,0,getWidth(),getHeight(),25,25);
                super.paintComponent(g); g2.dispose();
            }
        };
        f.setMaximumSize(new Dimension(350,55)); f.setFont(new Font("Arial",Font.PLAIN,16));
        f.setEchoChar((char)0); f.setForeground(SUBTEXT); f.setBackground(FIELD_BG);
        f.setCaretColor(FG); f.setBorder(BorderFactory.createEmptyBorder(10,15,10,15)); f.setOpaque(false);
        f.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){ if(String.valueOf(f.getPassword()).equals(ph)){f.setText("");f.setForeground(FG);f.setEchoChar('●');} }
            public void focusLost(FocusEvent e){ if(f.getPassword().length==0){f.setEchoChar((char)0);f.setText(ph);f.setForeground(SUBTEXT);} }
 });
        return f;
    }

    static JPanel createInfoCard(String label, String value) {
        JPanel c=new JPanel(new BorderLayout()){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20); g2.dispose();
            }
        };
        c.setOpaque(false); c.setBorder(BorderFactory.createEmptyBorder(12,15,12,15));
        JLabel lt=new JLabel(label); lt.setForeground(SUBTEXT); lt.setFont(new Font("Arial",Font.PLAIN,13));
        JLabel vt=new JLabel(value); vt.setForeground(FG); vt.setFont(new Font("Arial",Font.BOLD,14));
        c.add(lt,BorderLayout.WEST); c.add(vt,BorderLayout.CENTER); return c;
    }

    static String shortenDash(String s, int n){ return s.length()>n?s.substring(0,n-1)+"…":s; }
    static String sec2time(int s){ return (s/60)+":"+String.format("%02d",s%60); }

    static SongForPlaylist convertToPlaylistSong(Song song) {
        try {
            String[] p=song.getDuration().split(":");
            return new SongForPlaylist(song.getTitle(),song.getArtist(),Integer.parseInt(p[0])*60+Integer.parseInt(p[1]));
        }catch(Exception e){ return new SongForPlaylist(song.getTitle(),song.getArtist(),180); }
    }

    // ==================== MAIN ====================
    public static void main(String[] args) {
        try{ if(!library.loadFromFile()){ library.loadDefaults(); library.saveToFile(); } }
        catch(IOException e){ library.loadDefaults(); }

        JFrame mainScreen=new JFrame("UAN Player");
        mainScreen.setSize(400,650); mainScreen.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainScreen.setLayout(new BorderLayout());
        mainScreen.addWindowListener(new WindowAdapter(){ public void windowClosing(WindowEvent e){ audio.stop(); } });

        JLabel tagline=new JLabel("Welcome to the world of music",SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI",Font.BOLD,20)); tagline.setForeground(Color.WHITE);
        tagline.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));

        JPanel centerPanel=new JPanel(); centerPanel.setLayout(new BoxLayout(centerPanel,BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(18,18,18));

        showWelcomeScreen(mainScreen,centerPanel,tagline);
        mainScreen.setLocationRelativeTo(null); mainScreen.setVisible(true);
    }
}

     
