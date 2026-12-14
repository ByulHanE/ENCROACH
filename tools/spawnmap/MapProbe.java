package com.example.encroach.world.geo;
import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.util.*;
import java.util.concurrent.*;
public class MapProbe { public static void main(String[] a) throws Exception {
  double X0 = Double.parseDouble(a[0]), Z0 = Double.parseDouble(a[1]), X1 = Double.parseDouble(a[2]), Z1 = Double.parseDouble(a[3]);
  int N = Integer.parseInt(a[4]), M = (int) Math.round(N * (Z1 - Z0) / (X1 - X0));
  String out = a[5];
  byte[] kind = new byte[N * M]; short[] gr = new short[N * M]; byte[] wat = new byte[N * M];
  ExecutorService ex = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
  List<Future<?>> fs = new ArrayList<>();
  for (int j0 = 0; j0 < M; j0 += 16) { final int jj = j0; fs.add(ex.submit(() -> {
    Continent.Info in = new Continent.Info();
    for (int j = jj; j < Math.min(M, jj + 16); j++) for (int i = 0; i < N; i++) {
      int x = (int) (X0 + (i + 0.5) * (X1 - X0) / N), z = (int) (Z0 + (j + 0.5) * (Z1 - Z0) / M);
      Continent.info(x, z, in);
      int k = j * N + i;
      kind[k] = (byte) in.kind.ordinal(); gr[k] = (short) in.ground;
      wat[k] = (byte) (in.water == Integer.MIN_VALUE ? 0 : in.ocean ? 1 : in.lake ? 2 : in.river ? 3 : 4);
    }
  })); }
  for (Future<?> f : fs) f.get(); ex.shutdown();
  try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(out + "/grid.bin")))) {
    o.writeInt(N); o.writeInt(M); o.write(kind); for (short s : gr) o.writeShort(s); o.write(wat);
  }
  try (PrintWriter w = new PrintWriter(out + "/kinds.txt")) { for (Continent.Kind k : Continent.Kind.values()) w.println(k.name()); }
  // 고속도로
  try (PrintWriter w = new PrintWriter(out + "/hw.txt")) {
    for (Highways.Edge e : Highways.EDGES) { StringBuilder sb = new StringBuilder(); sb.append(e.route());
      for (int i = 0; i < e.px().length; i += Math.max(1, e.px().length / 400)) sb.append(' ').append((long) e.px()[i]).append(',').append((long) e.pz()[i]);
      sb.append(' ').append((long) e.px()[e.px().length - 1]).append(',').append((long) e.pz()[e.pz().length - 1]);
      w.println(sb); }
  }
  // 주 · 도 경계
  try (PrintWriter w = new PrintWriter(out + "/regions.txt")) {
    for (Places.Region r : Places.STATES) { StringBuilder sb = new StringBuilder(r.country + "\t" + r.name + "\t");
      for (int i = 0; i < r.poly.length; i += 2) sb.append((long) Geo.x(r.poly[i], r.poly[i + 1])).append(',').append((long) Geo.z(r.poly[i + 1])).append(' ');
      w.println(sb.toString().trim()); }
  }
  // 강
  try (PrintWriter w = new PrintWriter(out + "/rivers.txt")) {
    for (Object[] r : Rivers.DATA) { double[] p = (double[]) r[2]; StringBuilder sb = new StringBuilder(r[0] + "\t" + r[1] + "\t");
      for (int i = 0; i + 1 < p.length; i += 2) sb.append((long) Geo.x(p[i], p[i + 1])).append(',').append((long) Geo.z(p[i + 1])).append(' ');
      w.println(sb.toString().trim()); }
  }
  // 도시 + 공항 + 산업단지
  java.lang.reflect.Method as = com.example.encroach.world.city.Airport.class.getDeclaredMethod("site", Places.City.class); as.setAccessible(true);
  java.lang.reflect.Method ps = com.example.encroach.world.city.IndustrialPark.class.getDeclaredMethod("site", Places.City.class); ps.setAccessible(true);
  try (PrintWriter w = new PrintWriter(out + "/cities.txt")) {
    for (Places.City c : Places.CITIES) {
      String reg = ""; for (Places.Region r : Places.STATES) if (r.contains(c.lon, c.lat)) { reg = r.country + "|" + r.name; break; }
      String ap = "-", pk = "-";
      if (c.pop >= 3) { com.example.encroach.world.city.Airport.Site s = (com.example.encroach.world.city.Airport.Site) as.invoke(null, c); if (s.ok) ap = (s.x0 + (s.alongX ? 900 : 210)) + "," + (s.z0 + (s.alongX ? 210 : 900)); }
      if (c.pop >= 2) { com.example.encroach.world.city.IndustrialPark.Site s = (com.example.encroach.world.city.IndustrialPark.Site) ps.invoke(null, c); if (s.ok) pk = (s.x0 + 263) + "," + (s.z0 + 142); }
      w.println(c.id + "\t" + c.name + "\t" + c.en + "\t" + c.pop + "\t" + c.x + "\t" + c.z + "\t" + c.radius + "\t" + reg + "\t" + ap + "\t" + pk);
    }
  }
}}
