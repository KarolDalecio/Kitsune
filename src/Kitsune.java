import javax.swing.*;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

public final class Kitsune extends JPanel {
    static final int COLS=216, ROWS=120, CW=5, CH=9, W=ROWS*CH,H=ROWS*CH,FPS=30,N=360;
    static final String RAMP=" .:;ox%#@";
    static final byte[][] frames=new byte[N][];
    static final Font FONT=new Font(Font.MONOSPACED,Font.BOLD,9);
    static int style=0; static boolean color=true,paused=false; static long start=System.nanoTime(),held=0;
    static volatile boolean exporting=false;
    BufferedImage current; int last=-1;
    static void load() throws Exception {
        InputStream raw=Kitsune.class.getResourceAsStream("/frames.gz");
        if(raw==null) raw=Files.newInputStream(Path.of("assets","frames.gz"));
        try(DataInputStream in=new DataInputStream(new GZIPInputStream(raw))){for(int i=0;i<N;i++){frames[i]=new byte[COLS*ROWS*3];in.readFully(frames[i]);}}
    }
    static int hash(int n){n^=n>>>16;n*=0x7feb352d;n^=n>>>15;n*=0x846ca68b;return n^(n>>>16);}
    static BufferedImage render(int frame,int mode,boolean colored){
        BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB); Graphics2D g=im.createGraphics();
        g.setColor(new Color(2,4,8));g.fillRect(0,0,W,H);g.setFont(FONT);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        byte[] a=frames[frame];
        for(int y=0;y<ROWS;y++)for(int x=0;x<COLS;x++){
            int i=(y*COLS+x)*3,r=a[i]&255,b=a[i+2]&255,v=a[i+1]&255;
            double l=(.2126*r+.7152*v+.0722*b)/255.; double q=Math.pow(l,.43);
            if(q<.055)continue;
            double boost=1.18*Math.pow(Math.max(l,.012),-.48); int rr=Math.min(255,(int)(r*boost+16)),gg=Math.min(255,(int)(v*boost+16)),bb=Math.min(255,(int)(b*boost+16));
            if(!colored)rr=gg=bb=Math.min(255,(int)(q*255+25));
            g.setColor(new Color(rr,gg,bb));int px=x*CW+(W-COLS*CW)/2,py=y*CH;
            if(mode==0){int k=Math.max(1,Math.min(RAMP.length()-1,(int)Math.round(q*(RAMP.length()-1))));g.drawString(RAMP.substring(k,k+1),px,py+8);}
            else if(mode==1){int d=1+(int)(q*6);g.fillOval(px+(CW-d)/2,py+(CH-d)/2,d,d);}
            else {int count=1+(int)(q*19);for(int j=0;j<count;j++){int h=hash(i*31+j);g.fillRect(px+Math.floorMod(h,CW),py+Math.floorMod(h>>>8,CH),1+(q>.65?1:0),1);}}
        }g.dispose();return im;
    }
    static int frame(){return (int)(((paused?held:System.nanoTime()-start)/1_000_000_000.0*FPS)%N);}
    void refresh(){int f=frame();if(f!=last){current=render(f,style,color);last=f;repaint();}}
    void bind(String key,Runnable action){getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key),key);getActionMap().put(key,new AbstractAction(){public void actionPerformed(java.awt.event.ActionEvent e){action.run();}});}
    Kitsune(){setPreferredSize(new Dimension(800,800));setBackground(Color.BLACK);for(int i=0;i<3;i++){final int m=i;bind(""+(i+1),()->{style=m;last=-1;});}bind("C",()->{color=!color;last=-1;});bind("SPACE",()->{if(paused){start=System.nanoTime()-held;paused=false;}else{held=System.nanoTime()-start;paused=true;}});bind("R",()->{start=System.nanoTime();held=0;last=-1;});bind("S",()->{try{Files.createDirectories(Path.of("captures"));ImageIO.write(render(frame(),style,color),"png",Path.of("captures","kitsune-"+System.currentTimeMillis()+".png").toFile());}catch(Exception e){JOptionPane.showMessageDialog(this,e.toString());}});bind("E",()->{if(exporting)return;exporting=true;int m=style;boolean c=color;new Thread(()->{try{export(m,c);}catch(Exception e){SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(this,e.toString()));}finally{exporting=false;}}).start();});bind("ESCAPE",()->System.exit(0));new Timer(16,e->refresh()).start();}
    protected void paintComponent(Graphics g){super.paintComponent(g);if(current!=null){double s=Math.min(getWidth()/(double)W,getHeight()/(double)H);int w=(int)(W*s),h=(int)(H*s);((Graphics2D)g).setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(current,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);}}
    static void run(String... args)throws Exception{Process p=new ProcessBuilder(args).inheritIO().start();if(p.waitFor()!=0)throw new IOException("FFmpeg falhou");}
    static void export(int mode,boolean c)throws Exception{Path out=Path.of("export");Files.createDirectories(out);String name="kitsune-"+new String[]{"ascii","pontilhismo","areia"}[mode]+(c?"":"-mono");Path base=out.resolve(name);ImageIO.write(render(0,mode,c),"png",Path.of(base+".png").toFile());Process p=new ProcessBuilder("ffmpeg","-y","-f","rawvideo","-pix_fmt","rgb24","-s",W+"x"+H,"-r","30","-i","-","-an","-c:v","libx264","-pix_fmt","yuv420p",base+".mp4").redirectError(ProcessBuilder.Redirect.INHERIT).start();byte[] row=new byte[W*3];try(OutputStream os=new BufferedOutputStream(p.getOutputStream())){for(int f=0;f<N;f++){BufferedImage im=render(f,mode,c);int[] pixels=((DataBufferInt)im.getRaster().getDataBuffer()).getData();for(int y=0;y<H;y++){for(int x=0;x<W;x++){int rgb=pixels[y*W+x];row[x*3]=(byte)(rgb>>16);row[x*3+1]=(byte)(rgb>>8);row[x*3+2]=(byte)rgb;}os.write(row);}}}if(p.waitFor()!=0)throw new IOException("FFmpeg falhou");run("ffmpeg","-y","-i",base+".mp4","-vf","fps=15,scale=540:-1:flags=lanczos,split[a][b];[a]palettegen[p];[b][p]paletteuse",base+".gif");}
    public static void main(String[] args)throws Exception{load();if(args.length>0){int m=args.length>1?Integer.parseInt(args[1]):0;if(args[0].equals("--preview")){ImageIO.write(render(args.length>2?Integer.parseInt(args[2]):0,m,true),"png",new File("preview-"+m+".png"));return;}if(args[0].equals("--export")){export(m,true);return;}}SwingUtilities.invokeLater(()->{JFrame f=new JFrame("KITSUNE — After the Rain");f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);f.setContentPane(new Kitsune());f.pack();f.setLocationRelativeTo(null);f.setVisible(true);});}
}
