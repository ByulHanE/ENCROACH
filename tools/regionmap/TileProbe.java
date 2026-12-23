package com.example.encroach.world.city;
import java.io.*;
import java.util.*;
public class TileProbe { public static void main(String[] a) throws Exception {
  int cx = Integer.parseInt(a[0]), cz = Integer.parseInt(a[1]); Set<Integer> known = new HashSet<>(); for (String s : a[2].split(",")) known.add(Integer.parseInt(s));
  int[] levels = Arrays.stream(a[3].split(",")).mapToInt(Integer::parseInt).toArray();
  for (int L : levels) {
    double m = MapTiles.mpp(L);
    int tx0 = (int) Math.floor((cx - MapTiles.X0) / (MapTiles.T * m)) - 1, tz0 = (int) Math.floor((cz - MapTiles.Z0) / (MapTiles.T * m)) - 1;
    int[] img = new int[384 * 384]; long t0 = System.currentTimeMillis();
    for (int ty = 0; ty < 3; ty++) for (int tx = 0; tx < 3; tx++) {
      int[] t = MapTiles.tile(L, tx0 + tx, tz0 + ty, known);
      for (int j = 0; j < 128; j++) System.arraycopy(t, j * 128, img, (ty * 128 + j) * 384 + tx * 128, 128);
    }
    System.out.println("L" + L + " mpp=" + String.format("%.1f", m) + " 9 tiles ms=" + (System.currentTimeMillis() - t0));
    try (DataOutputStream o = new DataOutputStream(new FileOutputStream("/tmp/tile_L" + L + ".bin"))) { for (int v : img) o.writeInt(v); }
  }
}}
