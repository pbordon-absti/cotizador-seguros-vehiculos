"""Sintetiza una lista de frases con edge-tts (voces neuronales de Microsoft).

Uso:  python voz.py frases.json

frases.json es una lista de {"text", "voice", "rate", "pitch", "out"}. Reintenta cada frase
si el servicio falla y trabaja de a pocas en paralelo para no saturarlo.
"""
import asyncio
import json
import sys

import edge_tts

CONCURRENCIA = 3
REINTENTOS = 4


async def una(item, semaforo):
    async with semaforo:
        ultimo = None
        for intento in range(REINTENTOS):
            try:
                comunicador = edge_tts.Communicate(
                    item["text"],
                    item["voice"],
                    rate=item.get("rate", "+0%"),
                    pitch=item.get("pitch", "+0Hz"),
                    volume=item.get("volume", "+0%"),
                )
                await comunicador.save(item["out"])
                return
            except Exception as error:  # noqa: BLE001 - se reintenta ante cualquier falla de red
                ultimo = error
                await asyncio.sleep(1.5 * (intento + 1))
        raise RuntimeError(f"No se pudo generar la voz de: {item['text'][:60]!r} ({ultimo})")


async def main(ruta):
    with open(ruta, encoding="utf-8") as archivo:
        items = json.load(archivo)
    semaforo = asyncio.Semaphore(CONCURRENCIA)
    await asyncio.gather(*(una(item, semaforo) for item in items))


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("Uso: python voz.py frases.json")
    asyncio.run(main(sys.argv[1]))
