# craft-android

> **Build non ufficiali, per uso personale.** Questo repository non è affiliato a storytold né agli
> autori dei port citati sotto. Il porting e l'adattamento ad Android sono stati fatti con l'aiuto di
> un modello linguistico (LLM, Claude di Anthropic): il codice può contenere errori. Il software è
> fornito "così com'è", senza garanzie di alcun tipo; non mi assumo alcuna responsabilità per
> malfunzionamenti, perdita di dati o altri danni derivanti dal suo uso. Chi lo usa lo fa a proprio
> rischio. Le segnalazioni (Issues) sono disattivate e non c'è alcun impegno di manutenzione.
>
> *Unofficial builds for personal use only, not affiliated with storytold or the port authors listed
> below. The Android port was adapted with the help of a large language model (Claude by Anthropic)
> and may contain mistakes. Provided "as is", without warranty of any kind; I accept no liability for
> malfunctions, data loss or any other damage. Use at your own risk. No support, no maintenance
> commitment.*

Build Android di [WordCraft](https://github.com/storytold/wordcraft), compilate dal codice
ufficiale e firmate con una chiave mia. Il motore resta quello Rust originale; l'interfaccia Android
è in Kotlin (Jetpack Compose) e lo usa tramite un ponte JNI.

## Fonti

- **WordCraft**: [storytold/wordcraft](https://github.com/storytold/wordcraft), di storytold
  (MIT o Apache-2.0). Il motore, i formati e tutto ciò che non è nella cartella Android.
- **Port Android di WordCraft**: [VenTheZone/wordcraft](https://github.com/VenTheZone/wordcraft),
  cartella `apps/wordcraft-android` e aggiunte al motore, tag `android-v0.1.3`, commit `83d5c2a4`
  (MIT o Apache-2.0).

## Cosa c'è qui

- `wordcraft/app-android/`: l'app Android (Kotlin) e il crate del ponte JNI (`src/`), dal port di
  VenTheZone. Modifiche: versione presa dalla release ufficiale; pulsanti da 48 dp, icone da 28 dp
  e testo da 16 sp per l'uso col dito; tolto `smoke.sh` (emulatore).
- `wordcraft/engine.patch`: le aggiunte al motore che servono all'app (tasto penna, contatore delle
  copie negli appunti, chiave e opzioni di disegno delle pagine, font di sistema Android), circa 330
  righe, dallo stesso port.

## Come funziona

Ogni lunedì (o a mano da *Actions › wordcraft-android › Run workflow*) il workflow
`.github/workflows/wordcraft.yml`:

1. legge l'ultima release ufficiale di `storytold/wordcraft`; se è già stata compilata qui, si ferma;
2. scarica il codice di quella release, ci copia `wordcraft/app-android` come
   `apps/wordcraft-android` e applica `wordcraft/engine.patch`;
3. esegue i test del ponte, compila l'APK arm64 firmato e lo pubblica come release
   `wordcraft-vX.Y.Z`.

Se una release ufficiale rompe la patch, il workflow fallisce e la correzione va fatta a mano.

## Installazione

[Obtainium](https://github.com/ImranR98/Obtainium): aggiungere l'URL di questo repository e filtrare
i titoli delle release con l'espressione regolare `^WordCraft`.

## Firma

Secret del repository: `ANDROID_KEYSTORE_B64` (keystore PKCS12 in base64, alias `craft`) e
`ANDROID_KEYSTORE_PASSWORD`. La chiave non è nel repository.

## Licenza

MIT oppure Apache-2.0, a scelta, come WordCraft e il port di VenTheZone (`LICENSE-MIT`,
`LICENSE-APACHE`).
