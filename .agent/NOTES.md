# Noticed but NOT touched

- AGP 9.3.0 warns that it was tested through compileSdk 37.1 while the project uses 37.2. No dependency/SDK upgrade was made because it is outside the requested cleanup and could destabilize a green build.
- Compose JUnit v1 rule APIs still emit deprecation warnings. The attempted v2 migration was rolled back to the last proven green test environment rather than weakening or continuously rewriting tests. A future dedicated migration must account for continuous player/gesture animations and Robolectric idle monitoring.
- Intentional native Toasts, generic Dialog containers, hand-built clickable shells, WebView authentication, loader brand PNGs, and procedural artwork remain; they were not mislabeled as M3 components or migrated for cosmetic purity.
