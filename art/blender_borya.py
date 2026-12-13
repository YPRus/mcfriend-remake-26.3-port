#!/usr/bin/env python3
"""Собирает сцену Бори в Blender и рендерит превью поз.

Запуск (headless):
    blender --background --python art/blender_borya.py

Модель повторяет ванильную slim-модель игрока: жёсткие кубы, вращение
вокруг пивота. Нужна, чтобы смотреть позы без запуска игры.

Blender 5.x: экшен-API переехал на слоты, поэтому здесь только статичные
позы — для анимаций используй MCP-инструмент `blender.execute_blender_code`
и живую сцену.
"""
import math
import os

import bpy
from mathutils import Euler

HOME = os.path.expanduser("~")
OUT = os.path.join(HOME, "borya")
os.makedirs(OUT, exist_ok=True)

SKIN = os.environ.get(
    "BORYA_SKIN",
    "/media/Данные/experement_238/mcfriend-re/assets/assets/mcfriend/textures/entity/borya2.png",
)
if not os.path.exists(SKIN):
    # snap-версия Blender может не видеть /media — берём копию из дома
    SKIN = os.path.join(HOME, "borya2.png")

TEX = 64.0
FPS = 20

# (имя, from, to, uv, pivot) — пропорции slim-игрока, 1 блок = 16.
PARTS = [
    ("body", (-4, 12, -2), (4, 24, 2), (16, 16), (0, 24, 0)),
    ("head", (-4, 24, -4), (4, 32, 4), (0, 0), (0, 24, 0)),
    ("rightArm", (-7, 12, -2), (-4, 24, 2), (40, 16), (-5, 22, 0)),
    ("leftArm", (4, 12, -2), (7, 24, 2), (32, 48), (5, 22, 0)),
    ("rightLeg", (-4, 0, -2), (0, 12, 2), (0, 16), (-2, 12, 0)),
    ("leftLeg", (0, 0, -2), (4, 12, 2), (16, 48), (2, 12, 0)),
]

POSES = {
    "rest": {},
    "walk": {
        "rightArm": (35, 0, 0), "leftArm": (-35, 0, 0),
        "rightLeg": (-30, 0, 0), "leftLeg": (30, 0, 0), "body": (2, 0, 0),
    },
    "attack": {"body": (0, 15, 0), "rightArm": (-95, -20, 0)},
    "mine": {"body": (10, 0, 0), "rightArm": (-110, -10, 0), "leftArm": (-20, 0, 0)},
}


def uvs(u0, v0, w, h, d):
    """UV-прямоугольники шести граней скина (Minecraft box UV)."""
    return {
        "right": (u0, v0 + d, u0 + d, v0 + d + h),
        "left": (u0 + d + w, v0 + d, u0 + d + w + d, v0 + d + h),
        "front": (u0 + d, v0 + d, u0 + d + w, v0 + d + h),
        "back": (u0 + d + w + d, v0 + d, u0 + 2 * d + 2 * w, v0 + d + h),
        "top": (u0 + d, v0, u0 + d + w, v0 + d),
        "bottom": (u0 + d + w, v0, u0 + d + w + w, v0 + d),
    }


def reset():
    for obj in list(bpy.data.objects):
        bpy.data.objects.remove(obj, do_unlink=True)
    scene = bpy.context.scene
    scene.render.fps = FPS
    scene.render.resolution_x = 512
    scene.render.resolution_y = 512
    scene.render.image_settings.file_format = "PNG"
    try:
        scene.render.engine = "BLENDER_EEVEE"
    except TypeError:
        pass
    return scene


def material():
    mat = bpy.data.materials.new("BoryaSkin")
    mat.use_nodes = True
    nodes, links = mat.node_tree.nodes, mat.node_tree.links
    for node in list(nodes):
        nodes.remove(node)
    out = nodes.new("ShaderNodeOutputMaterial")
    bsdf = nodes.new("ShaderNodeBsdfPrincipled")
    tex = nodes.new("ShaderNodeTexImage")
    tex.image = bpy.data.images.load(SKIN)
    tex.interpolation = "Closest"
    bsdf.inputs["Roughness"].default_value = 1.0
    bsdf.inputs["Specular IOR Level"].default_value = 0.0
    links.new(tex.outputs["Color"], bsdf.inputs["Base Color"])
    links.new(bsdf.outputs["BSDF"], out.inputs["Surface"])
    return mat


def build(scene, mat):
    root = bpy.data.objects.new("borya", None)
    bpy.context.collection.objects.link(root)
    parts = {}
    for name, start, end, uv, pivot in PARTS:
        x1, y1, z1 = start
        x2, y2, z2 = end
        px, py, pz = pivot
        w, h, d = x2 - x1, y2 - y1, z2 - z1
        raw = [
            (x1, y1, z1), (x2, y1, z1), (x2, y2, z1), (x1, y2, z1),
            (x1, y1, z2), (x2, y1, z2), (x2, y2, z2), (x1, y2, z2),
        ]
        verts = [(x - px, -(z - pz), y - py) for (x, y, z) in raw]
        faces = [
            ([0, 3, 2, 1], "front"), ([4, 5, 6, 7], "back"),
            ([0, 4, 7, 3], "right"), ([1, 2, 6, 5], "left"),
            ([3, 7, 6, 2], "top"), ([0, 1, 5, 4], "bottom"),
        ]
        mesh = bpy.data.meshes.new(name)
        mesh.from_pydata(verts, [], [f for f, _ in faces])
        mesh.update()
        layer = mesh.uv_layers.new(name="UVMap")
        rects = uvs(uv[0], uv[1], w, h, d)
        for poly, (_, side) in zip(mesh.polygons, faces):
            u0, v0, u1, v1 = rects[side]
            corners = [
                (u0 / TEX, 1 - v1 / TEX), (u1 / TEX, 1 - v1 / TEX),
                (u1 / TEX, 1 - v0 / TEX), (u0 / TEX, 1 - v0 / TEX),
            ]
            for i, loop_index in enumerate(poly.loop_indices):
                layer.data[loop_index].uv = corners[i % 4]
        mesh.materials.append(mat)
        obj = bpy.data.objects.new(name, mesh)
        bpy.context.collection.objects.link(obj)
        obj.location = (px, -pz, py)
        obj.parent = root
        obj.rotation_mode = "QUATERNION"
        parts[name] = obj

    world = bpy.data.worlds.new("World")
    world.use_nodes = True
    bg = next(n for n in world.node_tree.nodes if n.type == "BACKGROUND")
    bg.inputs[0].default_value = (0.55, 0.60, 0.68, 1.0)
    bg.inputs[1].default_value = 1.4
    scene.world = world

    sun = bpy.data.objects.new("Sun", bpy.data.lights.new("Sun", "SUN"))
    sun.data.energy = 3.0
    sun.rotation_euler = (math.radians(55), math.radians(-10), math.radians(-35))
    bpy.context.collection.objects.link(sun)

    cam = bpy.data.objects.new("Camera", bpy.data.cameras.new("Camera"))
    cam.data.type = "ORTHO"
    cam.data.ortho_scale = 42
    cam.location = (0, 60, 16)
    cam.rotation_euler = (math.radians(90), 0, math.radians(180))
    bpy.context.collection.objects.link(cam)
    scene.camera = cam
    return parts, cam


def set_pose(parts, pose):
    for obj in parts.values():
        obj.rotation_quaternion = (1, 0, 0, 0)
    for name, (rx, ry, rz) in pose.items():
        obj = parts.get(name)
        if obj is None:
            continue
        # Minecraft (X, Y, Z) -> Blender: Rx, Rz(y), Ry(-z).
        obj.rotation_quaternion = (
            Euler((math.radians(rx), 0, 0), "XYZ").to_quaternion()
            @ Euler((0, 0, math.radians(ry)), "XYZ").to_quaternion()
            @ Euler((0, math.radians(-rz), 0), "XYZ").to_quaternion()
        )


def main():
    scene = reset()
    parts, cam = build(scene, material())
    for name, pose in POSES.items():
        set_pose(parts, pose)
        cam.location = (30, 52, 16)
        cam.rotation_euler = (math.radians(90), 0, math.radians(150))
        scene.render.filepath = os.path.join(OUT, f"preview_{name}.png")
        bpy.ops.render.render(write_still=True)
        print("render:", scene.render.filepath)
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, "borya.blend"))
    print("готово:", OUT)


if __name__ == "__main__":
    main()
