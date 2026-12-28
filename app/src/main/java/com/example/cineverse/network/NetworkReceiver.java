package com.example.cineverse.network;

import android.content.*;

public class NetworkReceiver extends BroadcastReceiver {
  private final Runnable refresh;

  public NetworkReceiver(Runnable refresh) {
    this.refresh = refresh;
  }

  @Override
  public void onReceive(Context context, Intent intent) {
    refresh.run();
  }
}
