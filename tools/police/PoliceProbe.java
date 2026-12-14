package com.example.encroach.world.city;
import java.io.*;
public class PoliceProbe { public static void main(String[] a) throws Exception {
  int W = Integer.parseInt(a[0]), D = Integer.parseInt(a[1]), floors = Integer.parseInt(a[2]);
  CityBuild.Bldg b = Facility.mk(0, 0, W, D, CityBuild.POLICE, floors, 4, Pal.B_PRECAST_LIGHT, Pal.B_GRANITE_DARK, Pal.GLASS_LB, Pal.B_VINYL_TILE, true, 12345, 0);
  b.intact = true; b.dmg = 0;
  PrintWriter w = new PrintWriter(new FileWriter(a[3]));
  w.println("c " + b.c + " zm " + b.zm + " fh " + b.fh + " floors " + floors);
  for (CityBuild.Unit u : b.units) w.println("unit " + u.idx + " side " + u.side + " x " + u.xa + ".." + u.xb + " z " + u.za + ".." + u.zb + " door " + u.door + " far " + u.farZ + " role " + Police.role(b, u, 1) + "," + Police.role(b, u, 2) + "," + Police.role(b, u, floors - 1));
  for (int z = -4; z < D + 2; z++) for (int x = -2; x < W + 2; x++) {
    short[] col = new short[384];
    if (x >= 0 && x < W && z >= 0 && z < D) CityBuild.building(x, z, b, col);
    StringBuilder sb = new StringBuilder(); sb.append(x).append(' ').append(z);
    for (int y = 64; y < 64 + floors * 4 + 1; y++) sb.append(' ').append(col[y - CityPlan.MIN_Y]);
    w.println(sb);
  }
  w.close();
  PrintWriter p = new PrintWriter(new FileWriter("/tmp/sprobe/pal.txt"));
  for (int i = 0; i < 32767; i++) if (Pal.NAME[i] != null) p.println(i + "\t" + Pal.NAME[i] + "\t" + Pal.COLOR[i]);
  p.close();
}}
