from PIL import Image

OUT = "src/main/resources/assets/reelsedition/textures/block/"

Image.open(
    ".cloud-attachments/cbbe8c9ded327f898d88a8fa65df43020090ff5093392de2b8fa673ab8ec0a06.webp"
).convert("RGBA").resize((48, 48), Image.NEAREST).save(OUT + "fent_reactor_front.png")
print("ok")
