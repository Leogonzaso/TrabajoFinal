function cambiarIdioma(idioma) {
    const url = new URL(window.location.href);
    url.searchParams.set("lang", idioma);
    window.location.href = url.toString();
}