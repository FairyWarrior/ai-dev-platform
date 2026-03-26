package com.aidevplatform.service.terminal;

import com.jcraft.jsch.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Service
public class SSHTerminalService {

    private static final Logger log = LoggerFactory.getLogger(SSHTerminalService.class);

    public Session createSSHSession(String host, int port, String username, String password, String privateKey)
            throws JSchException {
        JSch jsch = new JSch();

        if (privateKey != null && !privateKey.isBlank()) {
            jsch.addIdentity("key", privateKey.getBytes(StandardCharsets.UTF_8), null, null);
        }

        Session session = jsch.getSession(username, host, port);

        if (password != null && !password.isBlank()) {
            session.setPassword(password);
        }

        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        session.setTimeout(30000);
        session.connect();

        return session;
    }

    public ChannelShell openShellChannel(Session session) throws JSchException {
        ChannelShell channel = (ChannelShell) session.openChannel("shell");
        channel.setPtyType("xterm-256color");
        channel.setPtySize(120, 40, 640, 480);
        return channel;
    }

    public void startOutputForwarding(ChannelShell channel, WebSocketSession wsSession) throws IOException, JSchException {
        channel.connect();

        Thread outputThread = new Thread(() -> {
            try {
                InputStream is = channel.getInputStream();
                byte[] buffer = new byte[4096];
                int len;
                while ((len = is.read(buffer)) != -1 && wsSession.isOpen()) {
                    String output = new String(buffer, 0, len, StandardCharsets.UTF_8);
                    wsSession.sendMessage(new TextMessage(output));
                }
            } catch (IOException e) {
                if (wsSession.isOpen()) {
                    log.debug("SSH output stream closed");
                }
            }
        }, "ssh-output-" + wsSession.getId());
        outputThread.setDaemon(true);
        outputThread.start();
    }

    public void sendInput(ChannelShell channel, String input) throws IOException {
        OutputStream os = channel.getOutputStream();
        os.write(input.getBytes(StandardCharsets.UTF_8));
        os.flush();
    }
}
