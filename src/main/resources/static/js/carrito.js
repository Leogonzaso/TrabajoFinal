function addCart(formulario) {
    // 1. Obtención de datos y ruta (solo el ID del servicio)
    var idItem = $(formulario).find('input[name="idItem"]').val();
    var ruta = $(formulario).attr('action') || '/cliente/carrito/agregar'; // Lee la ruta del atributo 'action'

    // 2. Seguridad (CSRF Token)
    var csrfToken = $("meta[name='_csrf']").attr("content");
    var csrfHeader = $("meta[name='_csrf_header']").attr("content");

    // 3. Petición AJAX (solo se envía el ID del servicio)
    $.ajax({
        url: ruta,
        type: 'POST',
        data: {
            idItem: idItem
        },
        beforeSend: function (xhr) {
            if (csrfHeader && csrfToken) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        },
        success: function (response) {
            // Actualiza el fragmento HTML del carrito
            $("#resultBlock").html(response);
            console.log("Servicio agregado con cantidad por defecto (1).");
        },
        error: function (xhr, status, error) {
            // Manejo de errores
            var mensaje = xhr.responseText || 'Error en la conexión.';
            alert("Error al agregar servicio: " + mensaje);
        }
    });
}


