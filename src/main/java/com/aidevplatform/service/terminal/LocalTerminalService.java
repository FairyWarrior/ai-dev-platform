package com.aidevplatform.service.terminal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.*;
import java.nio.charset.StandardCharsets;

@Service
public class LocalTerminalService {

    private static final Logger log = LoggerFactory.getLogger(LocalTerminalService.class);

    public Process createTerminalProcess(String workingDirectory) throws IOException {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        ProcessBuilder pb;
        if (isWindows) {
            pb = new ProcessBuilder("cmd.exe")
                    .redirectErrorStream(true);
        } else {
            pb = new ProcessBuilder("/bin/bash", "-i")
                    .redirectErrorStream(true);
        }

        if (workingDirectory != null) {
            pb.directory(new File(workingDirectory));
        }

        return pb.start();
    }

    public void startOutputForwarding(Process process, WebSocketSession wsSession) {
        Thread outputThread = new Thread(() -> {
            try (InputStream is = process.getInputStream()) {
                byte[] buffer = new byte[4096];
                int len;
                while ((len = is.read(buffer)) != -1 && wsSession.isOpen()) {
                    String output = new String(buffer, 0, len, StandardCharsets.UTF_8);
                    wsSession.sendMessage(new TextMessage(output));
                }
            } catch (IOException e) {
                if (wsSession.isOpen()) {
                    log.debug("Terminal output stream closed");
                }
            }
        }, "terminal-output-" + wsSession.getId());
        outputThread.setDaemon(true);
        outputThread.start();
    }

    public void sendInput(Process process, String input) throws IOException {
        OutputStream os = process.getOutputStream();
        os.write(input.getBytes(StandardCharsets.UTF_8));
        os.flush();
    }
}
