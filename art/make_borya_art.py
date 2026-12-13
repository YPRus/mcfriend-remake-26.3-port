#!/usr/bin/env python3
"""Генерирует модель и анимации Бори в формате Bedrock (Blockbench).

    python3 art/make_borya_art.py

На выходе:
    art/borya.geo.json         — скелет ванильной slim-модели игрока
    art/borya.animations.json  — idle, walk, attack, mine, swim

Модель повторяет ванильную, поэтому её можно импортировать в Blockbench
(File -> Import -> Bedrock Geometry) и крутить кости без пересборки кубов.
Данные анимаций лежат в art/anim_data.py.
"""
import json
import pathlib

from anim_data import ANIMS

OUT = pathlib.Path(__file__).parent

# Ванильные пропорции slim-игрока (1 блок = 16 единиц).
BONES = [
    # имя, пивот, куб (origin, size, uv)
    ("body", [0, 24, 0], ([-4, 12, -2], [8, 12, 4], [16, 16])),
    ("head", [0, 24, 0], ([-4, 24, -4], [8, 8, 8], [0, 0])),
    ("rightArm", [-5, 22, 0], ([-7, 12, -2], [3, 12, 4], [40, 16])),
    ("leftArm", [5, 22, 0], ([4, 12, -2], [3, 12, 4], [32, 48])),
    ("rightLeg", [-2, 12, 0], ([-4, 0, -2], [4, 12, 4], [0, 16])),
    ("leftLeg", [2, 12, 0], ([0, 0, -2], [4, 12, 4], [16, 48])),
]


def geometry():
    bones = []
    for name, pivot, (origin, size, uv) in BONES:
        bones.append({
            "name": name,
            "pivot": pivot,
            "cubes": [{"origin": origin, "size": size, "uv": uv}],
        })
    return {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.borya",
                    "texture_width": 64,
                    "texture_height": 64,
                    "visible_bounds_width": 2,
                    "visible_bounds_height": 3,
                    "visible_bounds_offset": [0, 1, 0],
                },
                "bones": bones,
            }
        ],
    }


def animations():
    результат = {}
    for имя, клип in ANIMS.items():
        кости = {}
        for кость, кадры in клип["bones"].items():
            поворот = {}
            for время, (pitch, yaw, roll) in кадры:
                # Bedrock: [x, y, z]; загрузчик мода читает x как -pitch и т.д.
                поворот[f"{время:g}"] = [-pitch, -yaw, roll]
            кости[кость] = {"rotation": поворот}
        результат[f"animation.borya.{имя}"] = {
            "loop": клип["loop"],
            "animation_length": клип["length"],
            "bones": кости,
        }
    return {"format_version": "1.8.0", "animations": результат}


def main():
    (OUT / "borya.geo.json").write_text(
        json.dumps(geometry(), ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    (OUT / "borya.animations.json").write_text(
        json.dumps(animations(), ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    print("готово:", OUT / "borya.geo.json", OUT / "borya.animations.json")


if __name__ == "__main__":
    main()
