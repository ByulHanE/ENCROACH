package com.example.encroach.world.city;
import java.io.*;
public class SubProbe { public static void main(String[] args) throws Exception {
  boolean ns = args.length > 0 && args[0].equals("ew") ? false : true;
  Subway.Sys s = new Subway.Sys();
  Subway.Line L = new Subway.Line(ns, 0, -45, 345, 2); L.st = new int[]{0, 300}; L.names = new String[]{"Cedar Ave", "Grand Sq"}; s.lines.add(L);
  int Y0 = 36, Y1 = 68;
  PrintWriter w = new PrintWriter(new FileWriter(args.length > 1 ? args[1] : "/tmp/sprobe/dump.txt"));
  w.println("ns " + ns);
  for (int al = -40; al <= 40; al++) for (int ac = -13; ac <= 12; ac++) {
    int x = ns ? ac : al, z = ns ? al : ac;
    short[] col = new short[384];
    for (int y = CityPlan.MIN_Y; y < 64; y++) col[y - CityPlan.MIN_Y] = Pal.STONE;
    col[64 - CityPlan.MIN_Y] = Pal.SIDEWALK;
    if (Subway.covers(L, x, z)) { Subway.shell(s, L, x, z, col); Subway.details(s, L, x, z, col); }
    StringBuilder sb = new StringBuilder(); sb.append(al).append(' ').append(ac);
    for (int y = Y0; y <= Y1; y++) { short b = col[y - CityPlan.MIN_Y]; sb.append(' ').append(b); }
    w.println(sb);
  }
  w.close();
  PrintWriter p = new PrintWriter(new FileWriter("/tmp/sprobe/pal.txt"));
  for (int i = 0; i < 32767; i++) if (Pal.NAME[i] != null) p.println(i + "\t" + Pal.NAME[i] + "\t" + Pal.COLOR[i]);
  p.close();
  int[] out = new int[2];
  for (int al = -40; al <= 40; al++) for (int ac = -13; ac <= 12; ac++) { int x = ns ? ac : al, z = ns ? al : ac;
    String[] t = Subway.signAt(s, x, z, out); if (t != null) System.out.println("sign al="+al+" ac="+ac+" y="+out[0]+" f="+out[1]+" "+String.join("|", t));
    int[] c = Subway.carAt(s, x, z); if (c != null) System.out.println("car " + java.util.Arrays.toString(c)); }
}}
