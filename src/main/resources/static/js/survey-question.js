import {QuestionValidator} from "./QuestionValidator.js";
import {SurveyLeaveConfirmation} from "./indicators-hub/utils.js";

const preferNotToSay = document.querySelector("[name=preferNotToSay]");
const selectedOptions = document.querySelectorAll("[name=selectedOptionIds]");
const notApplicable = document.querySelector("[name=notApplicable]");
const other = document.querySelector("[name=other]");
const otherText = document.querySelector("[name=otherText]");
const choiceOrdering = document.querySelector("#choice-ordering");
const matrixPreferNotToSay = document.querySelectorAll(".single-choice-matrix .additional-option--prefer-not-to-say input");
const matrixSelectedOptions = document.querySelectorAll(".single-choice-matrix .response-option input");
const submitButton = document.querySelector("[type=submit]");
const questionValidator = new QuestionValidator(document.querySelector("form"));
const triggerValidation = () => setTimeout(() => questionValidator.validate(), 0);
const noneOfThen = document.querySelector("[value=none_of_them]");
const tabIndexableLabels = document.querySelectorAll("label[tabindex]");

new SurveyLeaveConfirmation(document.querySelector("form"));

handleNoneOfThemOption();
handleKeyboardActivationOfLabels();

questionValidator.addEventListener("validation:errors", (event) => {
    submitButton.disabled = true;
});
questionValidator.addEventListener("validation:success", (event) => {
    submitButton.disabled = false;
    //submitButton.focus();
});

questionValidator.validate();

other?.addEventListener("change", (event) => {
    if (preferNotToSay) {
        preferNotToSay.checked = false;
        syncAriaCheckedToLabel(preferNotToSay);
    }

    if (notApplicable) {
        notApplicable.checked = false;
        syncAriaCheckedToLabel(notApplicable);
    }
    otherText.value = "";
    otherText.closest("label").classList.toggle("is-hidden", !other.checked);
    otherText.focus();
    syncAriaCheckedToLabel(other);
    triggerValidation();
});

otherText?.addEventListener("input", (event) => {
    triggerValidation();
});

preferNotToSay?.addEventListener("change", (event) => {
    selectedOptions.forEach((option) => {
        option.checked = false;
        syncAriaCheckedToLabel(option);
    });
    if (notApplicable) {
        notApplicable.checked = false;
        syncAriaCheckedToLabel(notApplicable);
    }

    if (choiceOrdering) {
        resetChoiceOrdering();
    }

    if (other) {
        resetOther();
    }
    syncAriaCheckedToLabel(preferNotToSay);
    triggerValidation();
});

notApplicable?.addEventListener("change", (event) => {
    selectedOptions.forEach((option) => {
        option.checked = false;
        syncAriaCheckedToLabel(option);
    });
    if (preferNotToSay) {
        preferNotToSay.checked = false;
        syncAriaCheckedToLabel(preferNotToSay);
    }
    if (choiceOrdering) {
        resetChoiceOrdering();
    }

    if (other) {
        resetOther();
    }
    syncAriaCheckedToLabel(notApplicable);
    triggerValidation();
});

selectedOptions.forEach((option) => {
    option.addEventListener("change", (event) => {
        if (preferNotToSay) {
            preferNotToSay.checked = false
            syncAriaCheckedToLabel(preferNotToSay);
        }

        if (notApplicable) {
            notApplicable.checked = false;
            syncAriaCheckedToLabel(notApplicable);
        }
        syncAriaCheckedToLabel(option);
        triggerValidation();
    });
});

choiceOrdering?.addEventListener("click", (event) => {
    if (preferNotToSay) {
        preferNotToSay.checked = false
        syncAriaCheckedToLabel(preferNotToSay);
    }

    if (notApplicable) {
        notApplicable.checked = false;
        syncAriaCheckedToLabel(notApplicable);
    }
    triggerValidation();
});

choiceOrdering?.addEventListener("dragstart", (event) => {
    if (preferNotToSay) {
        preferNotToSay.checked = false
        syncAriaCheckedToLabel(preferNotToSay);
    }

    if (notApplicable) {
        notApplicable.checked = false;
        syncAriaCheckedToLabel(notApplicable);
    }
    triggerValidation();
});

choiceOrdering?.addEventListener("drop", (event) => {
    if (preferNotToSay) {
        preferNotToSay.checked = false
        syncAriaCheckedToLabel(preferNotToSay);
    }

    if (notApplicable) {
        notApplicable.checked = false;
        syncAriaCheckedToLabel(notApplicable);
    }
    triggerValidation();
});

matrixPreferNotToSay.forEach((preferNotToSayInput) => {
    preferNotToSayInput.addEventListener("change", (event) => {
        //matrixSubQuestionAnswers[0].preferNotToSay
        const subQuestionName = event.target.name.replace("preferNotToSay", "selectedOptionIds");
        matrixSelectedOptions.forEach((responseOption) => {
            if (responseOption.name === subQuestionName) {
                responseOption.checked = false;
                syncAriaCheckedToLabel(responseOption);
            }
        });
        syncAriaCheckedToLabel(preferNotToSayInput);
        triggerValidation();
    });
});

matrixSelectedOptions.forEach((responseOption) => {
    responseOption.addEventListener("change", (event) => {
        const subQuestionName = event.target.name.replace("selectedOptionIds", "preferNotToSay");
        matrixPreferNotToSay.forEach((preferNotToSayInput) => {
            if (preferNotToSayInput.name === subQuestionName) {
                preferNotToSayInput.checked = false;
                syncAriaCheckedToLabel(preferNotToSayInput);
            }
        });
        syncAriaCheckedToLabel(responseOption);
        triggerValidation();
    });
});

function resetChoiceOrdering() {
    if (!choiceOrdering) {
        return;
    }

    choiceOrdering.querySelectorAll('.column-to .choice-ordering-item').forEach((item) => {
        removeFromDropzone(item);
    })
}

function removeFromDropzone(choiceOrderingItem) {
    const itemContainers = document.querySelectorAll('.choice-ordering-item-container');
    const emptyItemContainer = Array.from(itemContainers).find(itemContainer => itemContainer.querySelector('.choice-ordering-item') === null);
    if (emptyItemContainer) {
        const input = choiceOrderingItem.querySelector("input");
        input.checked = false;
        syncAriaCheckedToLabel(input);
        emptyItemContainer.appendChild(choiceOrderingItem);
    }
}

function resetOther() {
    if (!other || !otherText) {
        return;
    }

    other.checked = false;
    syncAriaCheckedToLabel(other);
    otherText.value = "";
    otherText.closest("label").classList.add("is-hidden");
}

function handleNoneOfThemOption() {
    if (!noneOfThen) {
        return;
    }

    noneOfThen.addEventListener("change", (event) => {
        if (event.target.checked) {
            selectedOptions.forEach((option) => {
                if (option !== noneOfThen) {
                    option.checked = false;
                    syncAriaCheckedToLabel(option);
                }
            });

            triggerValidation();
        }
    });

    selectedOptions.forEach((option) => {
        option.addEventListener("change", (event) => {
            if (event.target.checked && event.target !== noneOfThen) {
                noneOfThen.checked = false;
                syncAriaCheckedToLabel(noneOfThen);
            }
            triggerValidation();
        });
    });
}

function handleKeyboardActivationOfLabels() {
    const spaceKey = " ";
    const enterKey = "Enter";
    tabIndexableLabels.forEach((label) => {
        label.addEventListener("keydown", (event) => {
            if (event.target !== label) {
                return;
            }
            if ([spaceKey, enterKey].includes(event.key)) {
                event.preventDefault();
                label.click();

                const subQuestionIndex = label.getAttribute("data-sub-question-index");
                if (subQuestionIndex) {
                    const nextSubQuestionLabel = document.querySelector(`label[data-sub-question-index="${+subQuestionIndex + 1}"]`);
                    if (nextSubQuestionLabel) {
                        nextSubQuestionLabel.focus();
                    }
                }
            }
        });
    });
}

function syncAriaCheckedToLabel(input) {
    const label = input.closest("label");
    if (label) {
        label.setAttribute("aria-checked", input.checked);
    }
}