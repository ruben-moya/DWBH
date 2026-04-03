import {SurveyLeaveConfirmation} from "./indicators-hub/utils.js";

const preferNotToSay = "PreferNotToSay";
const other = "Other";
const profileForm = document.querySelector("form");
const submitButton = profileForm.querySelector("button[type=submit]");
submitButton.disabled = true;

const translations = {
    preferNotToSay: window.translations?.preferNotToSay || "I prefer not to say",
    other: window.translations?.other || "Other",

}
const locale = window.locale || "en";

new SurveyLeaveConfirmation(profileForm);

const validator = $(document.createElement("form")).kendoValidator({
    rules: {
        otherTextRequired: function (input) {
            const value = input.val();
            if (value === other) {
                clearValidationMessages(input[0]);
                const container = input.closest(".profile-question__options");
                const otherInput = container.find(".response-option__other-text input[type=text]");
                return otherInput.val().trim() !== "";
            }

            return true;
        },
        required: function (input) {
            clearValidationMessages(input[0]);
            const value = input.val();
            return value !== "";
        }
    }
}).data("kendoValidator");
window.validator = validator;
profileForm.addEventListener("submit", e => {
    const allValid = areAllValid();

    if (!allValid) {
        e.preventDefault();
    }
});

document.querySelectorAll("select").forEach((select, index) => {
    const container = select.closest(".profile-question__options");
    const questionIndex = select.getAttribute("data-question-index");
    const sortSelectDataByText = select.getAttribute("data-sort-options-by-label") === "true";
    const preferNotToSayOption = container.querySelector(`input[name="answers[${questionIndex}].preferNotToSay"]`);
    const otherOption = container.querySelector(`input[name="answers[${questionIndex}].other"]`);

    const selectData = Array.from(select.options).map(option => {
        return {
            text: option.text,
            value: option.value
        }
    }).sort((a, b) => {
        if (sortSelectDataByText) {
            if (a.value === "" || b.value === "") return 0;
            return a.text.localeCompare(b.text, locale);
        }
        return 0;
    });

    if (preferNotToSayOption) {
        selectData.push({text: translations.preferNotToSay, value: preferNotToSay});
    }
    if (otherOption) {
        selectData.push({text: translations.other, value: other});
    }

    const value = getInitialValue(select, preferNotToSayOption, otherOption);
    const dropdownPlaceholder = container.querySelector(".dropdown-placeholder");
    const dropdownList = $(container.querySelector('.dropdown-placeholder')).kendoDropDownList({
        filter: "contains",
        size: "large",
        change: onDropdownValueChange,
        dataSource: {
            data: selectData
        },
        value,
        required: true,
        dataTextField: "text",
        dataValueField: "value"
    }).data("kendoDropDownList");
    if (index === 0) {
        dropdownList.focus();
    }
});


document.querySelectorAll(".response-option__other-text input[type=text]").forEach(input => {
    input.addEventListener("input", e => {
        const input = e.target;
        const container = input.closest(".profile-question__options");
        const dropdownPlaceholder = container.querySelector("div.dropdown-placeholder");
        submitButton.disabled = !areAllValid(false);
        validator.validateInput(dropdownPlaceholder);
    })
});

function areAllValid(showValidationMessages = false) {
    const allValid = Array.from(profileForm.querySelectorAll("div.dropdown-placeholder")).every(dropdownPlaceholder => {
        const $dropdownPlaceholder = $(dropdownPlaceholder);
        const isValid = validator.validateInput($dropdownPlaceholder);
        if (!showValidationMessages && dropdownPlaceholder.getAttribute("data-touched") !== "true") {
            clearValidationMessages(dropdownPlaceholder);
        }
        return isValid;
    });

    return allValid;
}

function getInitialValue(select, preferNotToSayOption, otherOption) {
    if (preferNotToSayOption && preferNotToSayOption.checked) {
        return preferNotToSay;
    } else if (otherOption && otherOption.checked) {
        return other;
    } else {
        return select.value;
    }
}

function setOther(otherOption, otherText) {
    if (otherOption && otherText) {
        otherOption.checked = true;
        otherText.closest(".response-option__other-text")?.classList.remove("is-hidden");
    }
}

function resetOther(otherOption, otherText) {
    if (otherOption && otherText) {
        otherOption.checked = false;
        otherText.closest(".response-option__other-text")?.classList.add("is-hidden");
        otherText.value = "";
    }
}

function resetPreferNotToSay(preferNotToSayOption) {
    if (preferNotToSayOption) {
        preferNotToSayOption.checked = false;
    }
}

function setPreferNotToSay(preferNotToSayOption) {
    if (preferNotToSayOption) {
        preferNotToSayOption.checked = true;
    }
}

function updateConnectedFields(kendoSelectPlaceholder, value) {
    const questionIndex = kendoSelectPlaceholder.getAttribute("data-question-index");
    const container = kendoSelectPlaceholder.closest(".profile-question__options");
    const realSelect = container.querySelector("select");
    const preferNotToSayOption = container.querySelector(`input[name="answers[${questionIndex}].preferNotToSay"]`);
    const otherOption = container.querySelector(`input[name="answers[${questionIndex}].other"]`);
    const otherText = container.querySelector(`input[name="answers[${questionIndex}].otherText"]`);


    realSelect.value = "";
    if (value === other) {
        setOther(otherOption, otherText);
        resetPreferNotToSay(preferNotToSayOption);
    } else {
        resetOther(otherOption, otherText);
    }

    if (value === preferNotToSay) {
        setPreferNotToSay(preferNotToSayOption);
        resetOther(otherOption, otherText);
    } else {
        resetPreferNotToSay(preferNotToSayOption);
    }

    if (value !== other && value !== preferNotToSay) {
        resetOther(otherOption, otherText);
        resetPreferNotToSay(preferNotToSayOption);
        realSelect.value = value;
    }
}

function clearValidationMessages(dropdownPlaceholder) {
    const messages = document.querySelectorAll(`.k-invalid-msg[data-for="${dropdownPlaceholder.id}"]`);
    messages.forEach(m => m.remove());
    const profileQuestion = dropdownPlaceholder.closest(".profile-question");
    if (profileQuestion) {
        profileQuestion.querySelectorAll('.k-invalid').forEach(el => el.classList.remove('k-invalid'));
    }
}

function onDropdownValueChange(e) {
    const dropdownPlaceholder = e.sender.element[0];
    dropdownPlaceholder.setAttribute("data-touched", "true");
    updateConnectedFields(dropdownPlaceholder, e.sender.value());
    if (areAllValid(false)) {
        submitButton.disabled = false;
    } else {
        submitButton.disabled = true;
    }
    validator.validateInput(e.sender.element);
}
