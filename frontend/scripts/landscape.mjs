import fs from "node:fs";
let seed = 43;
const rnd = () => {
  seed = (seed * 16807) % 2147483647;
  return (seed - 1) / 2147483646;
};
const out = [
  '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1600 820"><defs><linearGradient id="sky" x2="0" y2="1"><stop stop-color="#a5b4a0"/><stop offset="1" stop-color="#d5d4ac"/></linearGradient><linearGradient id="mist" x2="0" y2="1"><stop stop-color="#b8c6b7" stop-opacity=".45"/><stop offset="1" stop-color="#a4b99e" stop-opacity="0"/></linearGradient></defs><rect width="1600" height="820" fill="url(#sky)"/>',
];
const poly = (p, c) =>
  out.push(`<path d="M${p.map((a) => a.join(",")).join("L")}Z" fill="${c}"/>`);
const pt = (x, z, y) => [980 + (x - z) * 23, -180 + (x + z) * 11.5 - y * 22];
function cube(
  x,
  z,
  y,
  top = "#738d43",
  left = "#4f6832",
  right = "#607c38",
  h = 1,
) {
  let a = pt(x, z, y),
    b = pt(x + 1, z, y),
    c = pt(x + 1, z + 1, y),
    d = pt(x, z + 1, y),
    bb = pt(x + 1, z, y - h),
    cc = pt(x + 1, z + 1, y - h),
    dd = pt(x, z + 1, y - h);
  poly([d, c, cc, dd], left);
  poly([b, c, cc, bb], right);
  poly([a, b, c, d], top);
}
function height(x, z) {
  return Math.max(
    0,
    Math.round(
      2.5 +
        2 * Math.sin(x * 0.19) +
        2.5 * Math.cos(z * 0.18) +
        1.8 * Math.sin((x + z) * 0.16) +
        (x > 28 ? 3 : 0),
    ),
  );
}
for (let sum = 0; sum < 100; sum++)
  for (let x = 0; x <= sum; x++) {
    let z = sum - x;
    if (x > 54 || z > 48) continue;
    let h = height(x, z);
    const lake = (x - 25) ** 2 / 135 + (z - 22) ** 2 / 65 < 1;
    if (lake) {
      cube(
        x,
        z,
        1,
        ["#688e87", "#709790", "#7c9d90"][Math.floor(rnd() * 3)],
        "#426b62",
        "#537c70",
        2,
      );
      if (rnd() > 0.68) {
        let p = pt(x + 0.2, z + 0.2, 1.03);
        out.push(`<path d="m${p} 13,0" stroke="#b1c7a0" opacity=".5"/>`);
      }
    } else {
      let green = ["#71884a", "#7b9251", "#6e8546", "#849655", "#637e40"][
        Math.floor(rnd() * 5)
      ];
      cube(x, z, h, green, "#4e5c37", "#606a40", Math.max(1, h + 2));
      if (rnd() > 0.91 && h > 2) {
        cube(x + 0.3, z + 0.3, h + 1.5, "#756348", "#554731", "#645338", 1.5);
        for (let j = 0; j < 3; j++) {
          let yy = h + 2 + j * 0.8;
          cube(
            x - 0.3 + j * 0.15,
            z - 0.3 + j * 0.15,
            yy,
            "#526e37",
            "#304c2e",
            "#3d5c31",
            0.7,
          );
          cube(
            x + 0.6 - j * 0.1,
            z - 0.2 + j * 0.1,
            yy,
            "#5d783c",
            "#3a572e",
            "#456531",
            0.7,
          );
          cube(
            x - 0.2 + j * 0.1,
            z + 0.6 - j * 0.1,
            yy,
            "#5b743a",
            "#34502c",
            "#42602e",
            0.7,
          );
        }
      }
    }
  }
// A little lakeside cabin, drawn from individual blocks.
const hx = 29,
  hz = 16,
  base = height(hx, hz);
for (let s = 0; s < 10; s++)
  for (let dx = 0; dx < 6; dx++) {
    let dz = s - dx;
    if (dz < 0 || dz > 4) continue;
    for (let y = 0; y < 4; y++)
      cube(
        hx + dx,
        hz + dz,
        base + y,
        "#a39163",
        dx === 0 ? "#6d5539" : "#826641",
        "#9b7a4c",
      );
  }
// Warm windows on the two visible walls.
poly(
  [
    pt(hx + 6, hz + 1, base + 2.9),
    pt(hx + 6, hz + 2, base + 2.9),
    pt(hx + 6, hz + 2, base + 1.4),
    pt(hx + 6, hz + 1, base + 1.4),
  ],
  "#e5c878",
);
poly(
  [
    pt(hx + 1, hz + 5, base + 2.9),
    pt(hx + 2, hz + 5, base + 2.9),
    pt(hx + 2, hz + 5, base + 1.4),
    pt(hx + 1, hz + 5, base + 1.4),
  ],
  "#efd18b",
);
poly(
  [
    pt(hx + 3, hz + 5, base + 2),
    pt(hx + 4, hz + 5, base + 2),
    pt(hx + 4, hz + 5, base - 1),
    pt(hx + 3, hz + 5, base - 1),
  ],
  "#443a29",
);
for (let layer = 0; layer < 4; layer++)
  for (let dx = -1; dx < 7; dx++)
    for (let dz = -1 + layer; dz < 6 - layer; dz++)
      cube(
        hx + dx,
        hz + dz,
        base + 4 + layer,
        "#6c583b",
        "#453d2d",
        "#594a32",
        0.6,
      );
for (let j = 0; j < 4; j++)
  cube(hx + 4, hz + 1, base + 7 + j, "#797971", "#525850", "#676b60");
for (let i = 0; i < 5; i++) {
  let p = pt(hx + 4, hz + 1, base + 12 + i * 1.7);
  out.push(
    `<rect x="${p[0] + i * 8}" y="${p[1]}" width="${22 + i * 8}" height="${17 + i * 5}" fill="#d1d0b7" opacity="${0.35 - i * 0.05}"/>`,
  );
}
out.push('<rect width="1600" height="360" fill="url(#mist)"/></svg>');
fs.writeFileSync(
  new URL("../public/landscape.svg", import.meta.url),
  out.join(""),
);
