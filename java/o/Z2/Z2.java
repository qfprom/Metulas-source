package o;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import com.stormwiwormpi.metulas.ReturnService;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

// Usage statistics tasks. Suggested name: UsageTask.
public final class Z2 implements Runnable {
    public final int a;
    public final J4 b;
    public final long c;

    // Constructor: stores the values.
    public Z2(J4 shell, long time, int kind) {
        this.a = kind;
        this.b = shell;
        this.c = time;
    }

    // 0: play time per app over 750 days. 1: waits up to 0.65 s to see if the Oculus menu button opened the system menu.
    public final void run() {
        switch (this.a) {
            case 0: { // play time per app
                long time = this.c;
                J4 j4 = this.b;
                j4.getClass();
                try {
                    UsageStatsManager usagestats = (UsageStatsManager) j4.X0.getSystemService("usagestats");
                    HashMap hashMap = new HashMap();
                    List queryUsageStats = usagestats.queryUsageStats(3, time - 0xeaf625800L, time);
                    if (queryUsageStats != null) {
                        Iterator iterator = queryUsageStats.iterator();
                        while (iterator.hasNext()) {
                            UsageStats usageStats = (UsageStats) iterator.next();
                            Long long2 = (Long) hashMap.get(usageStats.getPackageName());
                            hashMap.put(usageStats.getPackageName(), Long.valueOf((long2 != null ? long2.longValue() : 0L) + usageStats.getTotalTimeInForeground()));
                        }
                    }
                    j4.P5(new O(j4, hashMap, 28));
                } catch (Throwable caught) {
                }
                break;
            }
            default: { // look for the system menu after the button
                J4 j42 = this.b;
                long time2 = this.c;
                j42.getClass();
                L53: {
                    try {
                        UsageStatsManager usagestats2 = (UsageStatsManager) j42.X0.getSystemService("usagestats");
                        UsageEvents.Event event = new UsageEvents.Event();
                        boolean flag = false;
                        m3 them3;
                        L48: {
                            L44: {
                                while (true) {
                                    if (System.currentTimeMillis() - time2 >= 650L || j42.X2 || !j42.e5 || j42.j3 || System.currentTimeMillis() < J4.aa || System.currentTimeMillis() < j42.f4) {
                                        break L53;
                                    }
                                    UsageEvents queryEvents = usagestats2.queryEvents(time2 - 450L, System.currentTimeMillis() + 1000L);
                                    while (queryEvents != null) {
                                        if (!queryEvents.hasNextEvent()) {
                                            break;
                                        }
                                        queryEvents.getNextEvent(event);
                                        if (event.getEventType() == 1) {
                                            String packageName = event.getPackageName();
                                            String text = event.getClassName() != null ? event.getClassName() : "";
                                            if (ReturnService.d(packageName, text) && event.getTimeStamp() > j42.e3 + 300L) {
                                                break L44;
                                            }
                                            if (packageName != null && !packageName.equals(j42.X0.getPackageName()) && !ReturnService.d(packageName, text) && event.getTimeStamp() >= time2 - 350L) {
                                                flag = true;
                                            }
                                        }
                                    }
                                    if (j42.X0.checkSelfPermission("android.permission.READ_LOGS") != 0 && !ReturnService.b(j42.X0) && !flag && !j42.j3 && System.currentTimeMillis() - time2 >= 220L && !j42.X2 && j42.e5 && System.currentTimeMillis() - j42.e3 > 600L) {
                                        break;
                                    }
                                    Thread.sleep(25L);
                                }
                                j42.e3 = System.currentTimeMillis();
                                them3 = new m3(j42, 6);
                                break L48;
                            }
                            j42.e3 = event.getTimeStamp();
                            them3 = new m3(j42, 6);
                        }
                        j42.P5(them3);
                    } catch (Exception caught) {
                    } catch (Throwable e) {
                        j42.d3.set(false);
                        throw e;
                    }
                }
                j42.d3.set(false);
                break;
            }
        }
    }
}
