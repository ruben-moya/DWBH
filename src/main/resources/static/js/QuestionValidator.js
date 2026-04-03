export class QuestionValidator extends EventTarget {
    constructor(form) {
        super();
        this.errors = [];
        this.form = form;
        this.bodyClassList = document.body.classList;
        this.questionType = this.parseQuestionType();
        this.inputs = {
            notApplicable: this.form.querySelector("[name=notApplicable]"),
            preferNotToSay: this.form.querySelector("[name=preferNotToSay]"),
            selectedOptionIds: Array.from(this.form.querySelectorAll("[name=selectedOptionIds]")),
            other: this.form.querySelector("[name=other]"),
            otherText: this.form.querySelector("[name=otherText]"),
        };
        this.matrixInputSets = Array.from(this.form.querySelectorAll("[data-sub-question-index]")).reduce((acc, element) => {
            const subquestionIndex = element.getAttribute("data-sub-question-index");
            const subQuestion = acc[subquestionIndex] || {preferNotToSay: null, selectedOptionIds: []};
            const preferNotToSay = element.querySelector(`[name="matrixSubQuestionAnswers[${subquestionIndex}].preferNotToSay"]`);
            const selectedOptionIds = element.querySelector(`[name="matrixSubQuestionAnswers[${subquestionIndex}].selectedOptionIds"]`);

            if (preferNotToSay) {
                subQuestion.preferNotToSay = preferNotToSay;
            } else if (selectedOptionIds) {
                subQuestion.selectedOptionIds.push(selectedOptionIds);
            }
            acc[subquestionIndex] = subQuestion;
            return acc;
        }, []).map((inputSet) => {
            return {
                preferNotToSay: inputSet.preferNotToSay,
                selectedOptionIds: inputSet.selectedOptionIds,
                isPreferNotToSayChecked: () => Boolean(inputSet.preferNotToSay?.checked),
                areAnyOptionsChecked: () => inputSet.selectedOptionIds.some((option) => option.checked)
            };
        })
    };


    parseQuestionType() {
        if (this.bodyClassList.contains("question-type-choice_ordering")) {
            return "choice_ordering";
        }
        if (this.bodyClassList.contains("question-type-single_choice")) {
            return this.questionType = "single_choice";
        }
        if (this.bodyClassList.contains("question-type-multiple_choice")) {
            return this.questionType = "multiple_choice";
        }
        if (this.bodyClassList.contains("question-type-single_choice_matrix")) {
            return this.questionType = "single_choice_matrix";
        }
        return null;
    }

    get isNotApplicableChecked() {
        return Boolean(this.inputs.notApplicable?.checked);
    }

    get isPreferNotToSayChecked() {
        return Boolean(this.inputs.preferNotToSay?.checked);
    }

    get isOtherChecked() {
        return Boolean(this.inputs.other?.checked);
    }

    get isOtherTextValid() {
        const otherTextValue = this.inputs.otherText?.value;
        return otherTextValue && otherTextValue.trim().length > 0;
    }

    get areAnyOptionsChecked() {
        return this.inputs.selectedOptionIds.some((option) => option.checked);
    }

    get areAllOptionsChecked() {
        return this.inputs.selectedOptionIds.every((option) => option.checked);
    }

    validateSingleChoice() {
        if (!(this.isPreferNotToSayChecked ^ this.isNotApplicableChecked ^ this.areAnyOptionsChecked)) {
            this.errors.push("either notApplicable, preferNotToSay, or selectedOptionIds should be checked");
        }

        if (!this.isPreferNotToSayChecked && !this.isNotApplicableChecked) {
            if (!this.areAnyOptionsChecked) {
                this.errors.push("selectedOptionIds should be checked");
            }
        }
    }

    validateMultipleChoice() {
        this.validateSingleChoice();
    }

    validateMatrixSingleChoice() {
        for (const matrixInputSet of this.matrixInputSets) {
            if (!(matrixInputSet.isPreferNotToSayChecked() ^ matrixInputSet.areAnyOptionsChecked())) {
                this.errors.push("either preferNotToSay or selectedOptionIds should be checked");
            }
        }
    }

    validateChoiceOrdering() {
        if (!(this.isNotApplicableChecked ^ this.isPreferNotToSayChecked ^ this.areAnyOptionsChecked)) {
            this.errors.push("either notApplicable, preferNotToSay, or other should be checked");
        }

        if (!this.isNotApplicableChecked && !this.isPreferNotToSayChecked) {
            if (!this.areAllOptionsChecked) {
                this.errors.push("all selectedOptionIds should be checked");
            }
        }

        if (this.isOtherChecked && !this.isOtherTextValid) {
            this.errors.push("otherText should be filled");
        }
    }

    validate() {
        this.errors = [];

        if (this.questionType === "single_choice") {
            this.validateSingleChoice();
        }

        if (this.questionType === "multiple_choice") {
            this.validateMultipleChoice();
        }

        if (this.questionType === "single_choice_matrix") {
            this.validateMatrixSingleChoice();
        }

        if (this.questionType === "choice_ordering") {
            this.validateChoiceOrdering();
        }

        if (this.errors.length > 0) {
            this.dispatchEvent(new CustomEvent("validation:errors", {detail: this.errors}));
        } else {
            this.dispatchEvent(new CustomEvent("validation:success"));
        }

        return this.errors;
    }


}