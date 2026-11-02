document.addEventListener("DOMContentLoaded", function () {

    const empresaSelect =
            document.getElementById("empresa");

    const equipoSelect =
            document.getElementById("equipo");

    const equipoDescripcion =
            document.getElementById("equipoDescripcion");

    const numeroSerie =
            document.getElementById("numeroSerie");

    function filtrarEquipos() {

        const empresaSeleccionada =
                empresaSelect.value;

        for (let opcion of equipoSelect.options) {

            if (opcion.value === "") {
                opcion.hidden = false;
                continue;
            }

            if (opcion.dataset.empresa === empresaSeleccionada) {

                opcion.hidden = false;

            } else {

                opcion.hidden = true;
            }
        }

        equipoSelect.value = "";

        equipoDescripcion.value = "";

        numeroSerie.value = "";
    }

    empresaSelect.addEventListener(
            "change",
            filtrarEquipos
    );

    equipoSelect.addEventListener(
            "change",
            function () {

                let opcion =
                        this.options[this.selectedIndex];

                equipoDescripcion.value =
                        opcion.dataset.modelo || "";

                numeroSerie.value =
                        opcion.dataset.serie || "";
            }
    );

});