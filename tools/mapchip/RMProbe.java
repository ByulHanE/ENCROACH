package com.example.encroach.world.city;
import com.example.encroach.world.geo.Places;
import java.io.*;
public class RMProbe { public static void main(String[] a) throws Exception {
  for (String en : a) {
    Places.City c = null; for (Places.City q : Places.CITIES) if (q.en.equals(en)) c = q;
    long t0 = System.currentTimeMillis();
    RegionMap.Result r = RegionMap.render(c);
    long t1 = System.currentTimeMillis();
    try (DataOutputStream o = new DataOutputStream(new FileOutputStream("/tmp/rm_" + en.replace(' ', '_') + ".bin"))) {
      o.writeInt(r.n); o.writeInt(r.r); for (int v : r.argb) o.writeInt(v);
      o.writeInt(r.marks.size()); for (int[] m : r.marks) { o.writeInt(m[0]); o.writeInt(m[1]); o.writeInt(m[2]); o.writeInt(m.length > 3 ? m[3] : 0); }
    }
    System.out.println(en + " R=" + r.r + " ms=" + (t1 - t0) + " marks=" + r.marks.size());
  }
}}
