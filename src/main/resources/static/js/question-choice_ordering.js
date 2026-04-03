window.addEventListener("DOMContentLoaded", initializeChoiceOrdering);


function initializeChoiceOrdering() {
    const draggableElements = document.querySelectorAll('.choice-ordering-item');

    draggableElements.forEach((element, index) => {
        element.addEventListener("dragstart", dragstartHandler);
        element.addEventListener("click", itemClickHandler);
        element.addEventListener("keydown", (evt) => {
            if (evt.key === "Enter" || evt.key === " ") {
                evt.preventDefault();
                const remainingDraggableElements = Array.from(document.querySelectorAll('.column-from .choice-ordering-item'));
                const currentElementIndex = remainingDraggableElements.indexOf(element);
                element.click();

                if (remainingDraggableElements.length > 0) {
                    remainingDraggableElements[(currentElementIndex + 1) % remainingDraggableElements.length].focus();
                }
            }
        });
    })

    const dropzones = document.querySelectorAll('.choice-ordering-dropzone');

    dropzones.forEach(dropzone => {
        dropzone.addEventListener("dragover", dragoverHandler);
        dropzone.addEventListener("drop", dropHandler);
    });
}

function itemClickHandler(ev) {
    const choiceOrderingItem = ev.target.classList.contains('choice-ordering-item') ? ev.target : ev.target.closest('.choice-ordering-item');
    const isInDropzone = choiceOrderingItem.closest('.choice-ordering-dropzone') !== null;
    if (isInDropzone) {
        removeFromDropzone(choiceOrderingItem);
    } else {
        moveToFirstEmptyDropzone(choiceOrderingItem);
    }
}

function removeFromDropzone(choiceOrderingItem) {
    const itemContainers = document.querySelectorAll('.choice-ordering-item-container');
    const emptyItemContainer = Array.from(itemContainers).find(itemContainer => itemContainer.querySelector('.choice-ordering-item') === null);
    if (emptyItemContainer) {
        choiceOrderingItem.querySelector("input").checked = false;
        emptyItemContainer.appendChild(choiceOrderingItem);
    }
}

function moveToFirstEmptyDropzone(choiceOrderingItem) {
    const dropzones = document.querySelectorAll('.choice-ordering-dropzone');
    const emptyDropzone = Array.from(dropzones).find(dropzone => dropzone.querySelector('.choice-ordering-item') === null);

    if (emptyDropzone) {
        emptyDropzone.appendChild(choiceOrderingItem);
        choiceOrderingItem.querySelector("input").checked = true;
    }
}

function dragstartHandler(ev) {
    // Add the target element's id to the data transfer object
    const choiceOrderingItem = ev.target.classList.contains('choice-ordering-item') ? ev.target : ev.target.closest('.choice-ordering-item');
    ev.dataTransfer.dropEffect = "move";
    ev.dataTransfer.setData("text/plain", choiceOrderingItem.id);
    ev.dataTransfer.setData("text/html", choiceOrderingItem.outerHTML);
}

function dragoverHandler(ev) {
    ev.preventDefault();
    ev.dataTransfer.dropEffect = "move";
}

function dropHandler(ev) {
    ev.preventDefault();
    const dropzone = ev.target.classList.contains('choice-ordering-dropzone') ? ev.target : ev.target.closest('.choice-ordering-dropzone');
    const anotherItemAlreadyInDropzone = dropzone.querySelector('.choice-ordering-item');
    // Get the id of the target and add the moved element to the target's DOM
    const draggedElementId = ev.dataTransfer.getData("text/plain");
    const draggedChoiceOrderingItem = document.getElementById(draggedElementId);
    if (!draggedChoiceOrderingItem) {
        return;
    }

    if (anotherItemAlreadyInDropzone) {
        const wasDraggedItemInDropzone = draggedChoiceOrderingItem.closest('.choice-ordering-dropzone') !== null;
        if (wasDraggedItemInDropzone) {
            const draggedItemOriginalDropzone = draggedChoiceOrderingItem.closest('.choice-ordering-dropzone');
            draggedItemOriginalDropzone.appendChild(anotherItemAlreadyInDropzone);
        } else {
            removeFromDropzone(anotherItemAlreadyInDropzone);
        }
    }
    dropzone.appendChild(draggedChoiceOrderingItem);
    draggedChoiceOrderingItem.querySelector("input").checked = true;
}