package com.example.encroach.world.city;
public class XProbe { public static void main(String[] a) {
  Subway.Sys s = new Subway.Sys();
  Subway.Line A = new Subway.Line(true, 0, -45, 345, 2); A.st = new int[]{0, 300}; A.names = new String[]{"a","b"}; s.lines.add(A);
  Subway.Line B = new Subway.Line(false, 150, -400, 400, 1); B.st = new int[]{-300, 300}; B.names = new String[]{"c","d"}; s.lines.add(B);
  for (int y : new int[]{41, 44, 48}) { System.out.println("y="+y);
  for (int z = 130; z <= 170; z++) { StringBuilder sb = new StringBuilder();
    for (int x = -20; x <= 20; x++) { short[] col = new short[384];
      for (int yy = CityPlan.MIN_Y; yy < 64; yy++) col[yy - CityPlan.MIN_Y] = Pal.STONE;
      for (Subway.Line L : s.lines) if (Subway.covers(L, x, z)) Subway.shell(s, L, x, z, col);
      for (Subway.Line L : s.lines) if (Subway.covers(L, x, z)) Subway.details(s, L, x, z, col);
      String n = Pal.NAME[col[y - CityPlan.MIN_Y]];
      sb.append(n.equals("minecraft:air") ? '.' : n.contains("track") || n.contains("cr_") ? '#' : n.contains("stone") && !n.contains("slab") ? ' ' : n.contains("slab") ? '_' : 'X'); }
    System.out.println(sb); } }
}}
