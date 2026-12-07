# Regras do R8/ProGuard (minify está desligado no release).
# Mantém os modelos usados pelo Gson caso o minify seja ativado no futuro.
-keep class br.ufu.techversus.data.dto.** { *; }
