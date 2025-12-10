package com.example.roboticarm;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

public class DeviceList extends AppCompatActivity {
    List<String> deviceIPs = new ArrayList<>();
    List<String> deviceNames = new ArrayList<>();
    TextView title;
    ListView listView;
    SwipeRefreshLayout swipeRefreshLayout;
    DevicesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_list);

        title = findViewById(R.id.tv_activeDevices);
        listView = findViewById(R.id.list);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        adapter = new DevicesAdapter();
        listView.setAdapter(adapter);

        title.setText("scanning for devices...");
        new DiscoverTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, android.view.View view, int position, long id) {
                Intent intent = new Intent(DeviceList.this, SingleMotorControlActivity.class);
                intent.putExtra("ip_add", deviceIPs.get(position));
                startActivity(intent);
                finish();
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                reloadDevices();
            }
        });
    }

    private void reloadDevices() {
        title.setText("scanning for devices...");
        deviceNames.clear();
        deviceIPs.clear();
        adapter.notifyDataSetChanged();
        new DiscoverTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    class DevicesAdapter extends BaseAdapter {
        @Override public int getCount() { return deviceNames.size(); }
        @Override public Object getItem(int i) { return deviceNames.get(i); }
        @Override public long getItemId(int i) { return i; }
        @Override public android.view.View getView(int i, android.view.View view, android.view.ViewGroup parent) {
            TextView tv;
            if (view == null) {
                tv = new TextView(DeviceList.this);
                tv.setPadding(24, 24, 24, 24);
                tv.setTextSize(18);
            } else {
                tv = (TextView) view;
            }
            tv.setText(deviceNames.get(i));
            return tv;
        }
    }

    private class DiscoverTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            try {
                deviceNames = new ArrayList<>();
                deviceIPs = new ArrayList<>();
                InetAddress group = InetAddress.getByName("239.255.255.250");
                MulticastSocket s = new MulticastSocket(1800);
                s.joinGroup(group);
                byte[] search = "M-SEARCH * HTTP/1.1\r\n".getBytes();
                s.send(new DatagramPacket(search, search.length, group, 1800));
                byte[] buf = new byte[1000];
                s.setSoTimeout(1000);
                DatagramPacket recv = new DatagramPacket(buf, buf.length);
                try { s.receive(recv); } catch (SocketTimeoutException e) { /* continue loop */ }
                boolean finished = false;
                while (!finished) {
                    try {
                        s.receive(recv);
                        String received = new String(recv.getData(), 0, recv.getLength());
                        if (received.contains("DeviceName:")) {
                            String deviceName = received.split("DeviceName:")[1].split("\r\n")[0];
                            deviceNames.add(deviceName);
                            deviceIPs.add(recv.getAddress().toString().replace("/", ""));
                        }
                    } catch (SocketTimeoutException e) {
                        finished = true;
                    }
                }
                s.leaveGroup(group);
                s.close();
            } catch (UnknownHostException e) {
            } catch (IOException e) {
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (deviceNames.isEmpty()) {
                title.setText("No Devices Found");
            } else {
                title.setText("Active Devices");
            }
            adapter.notifyDataSetChanged();
            if (swipeRefreshLayout != null) {
                swipeRefreshLayout.setRefreshing(false);
            }
        }
    }
}


