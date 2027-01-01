package o;

import android.util.Log;
import com.stormwiwormpi.metulas.WindowLink;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

// Tasks without an owner, merged by R8. Suggested name: StaticTask.
public final class Z1 implements Runnable {
    public final int a;

    // Constructor: stores the values.
    public Z1(int kind) {
        this.a = kind;
    }

    // a selects the task.
    public final void run() {
        switch (this.a) {
            case 0: { // server on 127.0.0.1:44041 for the OpenXR layer clients
                ServerSocket serverSocket;
                B11: while (true) {
                    serverSocket = null;
                    while (true) {
                        if (!d2.b) {
                            break B11;
                        }
                        L26: {
                            if (serverSocket != null) {
                                try {
                                    if (!serverSocket.isClosed()) {
                                        break L26;
                                    }
                                } catch (Throwable caught) {
                                    break;
                                }
                            }
                            ServerSocket serverSocket2;
                            try {
                                serverSocket2 = new ServerSocket(44041, 4, InetAddress.getByName("127.0.0.1"));
                            } catch (Throwable caught) {
                                break;
                            }
                            try {
                                serverSocket2.setReuseAddress(true);
                                Log.w("Metulas", "OverlayBridgeServer listening on 127.0.0.1:44041");
                            } catch (Throwable caught) {
                                serverSocket = serverSocket2;
                                break;
                            }
                            serverSocket = serverSocket2;
                        }
                        try {
                            Socket accept = serverSocket.accept();
                            accept.setTcpNoDelay(true);
                            try {
                                accept.setSendBufferSize(0x00200000);
                            } catch (Throwable caught) {
                            }
                            try {
                                accept.setReceiveBufferSize(0x00200000);
                            } catch (Throwable caught) {
                            }
                            Thread thread = new Thread(new D(accept, 8), "metulas-xr-client");
                            thread.setDaemon(true);
                            thread.start();
                        } catch (Throwable caught) {
                            break;
                        }
                    }
                    if (serverSocket != null) {
                        try {
                            serverSocket.close();
                        } catch (Throwable caught) {
                        }
                    }
                    try {
                        Thread.sleep(1000L);
                    } catch (InterruptedException caught) {
                        return;
                    }
                }
                if (serverSocket != null) {
                    try {
                        serverSocket.close();
                    } catch (Throwable caught) {
                    }
                }
                break;
            }
            case 1: // set d2.w to 0
                d2.w.set(0);
                break;
            case 2: // WindowLink.g
                WindowLink.g();
                break;
            case 3: // empty click handler
                break;
            case 4: // empty click handler
                break;
            default: // end the process after 0.1 s
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException caught) {
                }
                System.exit(0);
                break;
        }
    }
}
