package com.example.encroach.world.city;
import java.io.*;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
public class ViewProbe { public static void main(String[] a) throws Exception {
  double cx = Double.parseDouble(a[0]), cz = Double.parseDouble(a[1]), mpp = Double.parseDouble(a[2]);
  int w = Integer.parseInt(a[3]), h = Integer.parseInt(a[4]); double ps = Double.parseDouble(a[5]);
  Set<Integer> known = new HashSet<>(); for (String s : a[6].split(",")) known.add(Integer.parseInt(s));
  BufferedImage world = ImageIO.read(new File("/home/claude/encroach/src/main/resources/assets/encroach/textures/gui/world_terminal.png"));
  int W = (int) (w * ps), H = (int) (h * ps); double smpp = mpp / ps;
  int L = Math.max(0, Math.min(MapTiles.MAX, (int) Math.ceil(Math.log(MapTiles.mpp(0) / smpp) / Math.log(2))));
  Map<Long, int[]> tiles = new HashMap<>();
  BufferedImage out = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
  double wx0 = cx - w / 2.0 * mpp, wz0 = cz - h / 2.0 * mpp;
  for (int j = 0; j < H; j++) for (int i = 0; i < W; i++) {
    double wx = wx0 + (i + 0.5) * smpp, wz = wz0 + (j + 0.5) * smpp;
    int col;
    if (L == 0) { int u = (int) ((wx - MapTiles.X0) / MapTiles.mpp(0)), v = (int) ((wz - MapTiles.Z0) / MapTiles.mpp(0)); col = u >= 0 && v >= 0 && u < 2560 && v < 2560 ? world.getRGB(u, v) : 0x061A22; }
    else {
      double tw = MapTiles.T * MapTiles.mpp(L);
      int tx = (int) Math.floor((wx - MapTiles.X0) / tw), tz = (int) Math.floor((wz - MapTiles.Z0) / tw);
      long key = ((long) tx << 32) ^ (tz & 0xffffffffL);
      int[] t = tiles.computeIfAbsent(key, k -> MapTiles.tile(L, tx, tz, known));
      int u = (int) ((wx - MapTiles.X0 - tx * tw) / MapTiles.mpp(L)), v = (int) ((wz - MapTiles.Z0 - tz * tw) / MapTiles.mpp(L));
      col = t[Math.min(127, v) * 128 + Math.min(127, u)];
    }
    out.setRGB(i, j, col & 0xFFFFFF);
  }
  ImageIO.write(out, "png", new File(a[7]));
  System.out.println("L=" + L + " tiles=" + tiles.size());
}}
