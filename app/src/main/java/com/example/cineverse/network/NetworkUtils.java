package com.example.cineverse.network;

import android.content.Context;
import android.net.*;

public final class NetworkUtils {
  public static boolean online(Context c) {
    ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
    NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
    return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
  }
}
