/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.WindowConstants;
/**
 *
 * @author Asus
 */
public final class WindowManager {
    private static final Map<Class<? extends JFrame>, JFrame> WINDOWS = new HashMap<>();

    private WindowManager() {}

    public static synchronized <T extends JFrame> void open(Class<T> type, Supplier<T> factory) {
        JFrame frame = WINDOWS.get(type);
        
        // Jika form belum dibuat atau sudah ditutup (dispose), buat baru
        if (frame == null || !frame.isDisplayable()) {
            frame = factory.get();
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            
            JFrame trackedFrame = frame;
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    synchronized (WindowManager.class) {
                        WINDOWS.remove(type, trackedFrame);
                    }
                }
            });
            WINDOWS.put(type, frame);
        }
        
        // Jika form sedang di-minimize, kembalikan ke normal
        if ((frame.getExtendedState() & Frame.ICONIFIED) == Frame.ICONIFIED) {
            frame.setExtendedState(Frame.NORMAL);
        }
        
        // Tampilkan dan bawa ke depan
        frame.setVisible(true);
        frame.toFront();
        frame.requestFocus();
    }

    public static synchronized void closeAll() {
        for (JFrame frame : new ArrayList<>(WINDOWS.values())) {
            frame.dispose();
        }
        WINDOWS.clear();
    }
}
