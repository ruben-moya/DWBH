package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.enums.QuestionArea;
import com.cisco.gctechops.wellnesshub.enums.QuestionStyle;
import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import com.cisco.gctechops.wellnesshub.models.MatrixSubQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionsModel;
import com.cisco.gctechops.wellnesshub.models.LocalizedString;
import com.cisco.gctechops.wellnesshub.models.ResponseOption;
import com.cisco.gctechops.wellnesshub.utils.ResponseOptionUtils;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SurveyService {
    public SurveyQuestionsModel getSurveyQuestionsModel() {
        return this.getSurveyQuestionsModel(0);
    }

    public SurveyQuestionsModel getSurveyQuestionsModel(int skip) {

        return new SurveyQuestionsModel(getSurveyQuestions()
                                                .stream()
                                                .skip(skip)
                                                .collect(Collectors.toCollection(ArrayList::new)));
    }

    public List<SurveyQuestion> getSurveyQuestions() {
        var SPANISH = ResponseOptionUtils.SPANISH;
        return List.of(/*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("1")
                        .dimensionName("life-satisfaction")
                        .indicatorCategory(List.of(new LocalizedString("Life satisfaction"),
                                                   new LocalizedString("Satisfaction à l'égard de la vie",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Satisfacción vital",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("How satisfied are you with your life as a whole these days?"),
                                          new LocalizedString("Dans l'ensemble, dans quelle mesure êtes-vous satisfait(e) de votre vie ces derniers temps ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("¿Qué tan satisfecho está con su vida en general en estos días?",
                                                              SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.CIRCLE)
                        .area(QuestionArea.SURVEY)
                        .calculateMedian(true)
                        .responseOptions(ResponseOptionUtils.generate11GradeResponseOptions(List.of(new LocalizedString("Extremely unsatisfied"),
                                                                                                    new LocalizedString("Extrêmement insatisfait",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("Extremadamente insatisfecho",
                                                                                                                        SPANISH)),
                                                                                            List.of(new LocalizedString("Extremely satisfied"),
                                                                                                    new LocalizedString("Extrêmement satisfait",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("Extremadamente satisfecho",
                                                                                                                        SPANISH))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("2")
                        .dimensionName("life-satisfaction")
                        .indicatorCategory(List.of(new LocalizedString("Life satisfaction"),
                                                   new LocalizedString("Satisfaction à l'égard de la vie",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Satisfacción vital",
                                                                       SPANISH)))

                        .question(List.of(new LocalizedString("Overall, to what extent do you feel the things you do in your life are worthwhile?"),
                                          new LocalizedString("Dans l'ensemble, dans quelle mesure pensez-vous que les choses que vous faites dans votre vie en valent la peine ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En general, ¿hasta qué punto sientes que las cosas que haces en tu vida valen la pena?",
                                                              SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.CIRCLE)
                        .area(QuestionArea.SURVEY)
                        .calculateMedian(true)
                        .responseOptions(ResponseOptionUtils.generate11GradeResponseOptions(List.of(new LocalizedString("Extremely unsatisfied"),
                                                                                                    new LocalizedString("Extrêmement insatisfait",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("Extremadamente insatisfecho",
                                                                                                                        SPANISH)),
                                                                                            List.of(new LocalizedString("Extremely satisfied"),
                                                                                                    new LocalizedString("Extrêmement satisfait",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("Extremadamente satisfecho",
                                                                                                                        SPANISH))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("3")
                        .dimensionName("life-satisfaction")
                        .indicatorCategory(List.of(new LocalizedString("Life satisfaction"),
                                                   new LocalizedString("Satisfaction à l'égard de la vie",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Satisfacción vital",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("How often did you feel lonely over the past four weeks?"),
                                          new LocalizedString("Combien de fois vous êtes-vous senti(e) seul(e) au cours des 4 dernières semaines ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("¿Con qué frecuencia se ha sentido solo durante las últimas cuatro semanas?",
                                                              SPANISH)))
                        .style(QuestionStyle.HORIZONTAL)
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(ResponseOptionUtils.generateTimeScaleResponseOptions())
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("4")
                        .type(QuestionType.SINGLE_CHOICE_MATRIX)
                        .area(QuestionArea.SURVEY)
                        .dimensionName("health")
                        .indicatorCategory(List.of(new LocalizedString("Health"),
                                                   new LocalizedString("Santé",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Salud",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("Over the past two weeks…"),
                                          new LocalizedString("Au cours des 2 dernières semaines…",
                                                              Locale.FRENCH),
                                          new LocalizedString("Durante las últimas dos semanas…",
                                                              SPANISH)))
                        .matrixSubQuestions(Arrays.asList(MatrixSubQuestion
                                                                  .builder()
                                                                  .id("1")
                                                                  .question(List.of(new LocalizedString("I have felt cheerful and in good spirits"),
                                                                                    new LocalizedString("je me suis senti(e) joyeux(se) et de bonne humeur.",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("me he sentido alegre y de buen humor.",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("2")
                                                                  .question(List.of(new LocalizedString("I have felt calm and relaxed"),
                                                                                    new LocalizedString("je me suis senti(e) calme et détendu(e).",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("me he sentido tranquila y relajada.",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("3")
                                                                  .question(List.of(new LocalizedString("I have felt active and vigorous"),
                                                                                    new LocalizedString("je me suis senti(e) actif(ve) et vigoureux(se).",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("me he sentido activa y vigorosa.",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("4")
                                                                  .question(List.of(new LocalizedString("I woke up feeling fresh and rested"),
                                                                                    new LocalizedString("je me suis réveillé(e) frais/fraîche et reposé(e).",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("me desperté sintiéndome fresca y descansada.",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("5")
                                                                  .question(List.of(new LocalizedString("My daily life has been filled with things that interest me"),
                                                                                    new LocalizedString("ma vie quotidienne a été remplie de choses qui m'intéressent.",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("mi vida diaria ha estado llena de cosas que me interesan.",
                                                                                                        SPANISH)))
                                                                  .build()))
                        .responseOptions(ResponseOptionUtils.generateTimeScaleResponseOptions())
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("5")
                        .dimensionName("health")
                        .indicatorCategory(List.of(new LocalizedString("Health"),
                                                   new LocalizedString("Santé",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Salud",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("Have you used any of the following internet-connected devices for private purposes?"),
                                          new LocalizedString("Avez-vous utilisé à des fins privées l'un des appareils suivants connectés à Internet ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("¿Ha utilizado alguno de los siguientes dispositivos conectados a Internet con fines privados? ",
                                                              SPANISH)))

                        .questionHint(List.of(new LocalizedString("(Select all that apply)"),
                                              new LocalizedString("(Sélectionnez toutes les réponses qui s'appliquent)",
                                                                  Locale.FRENCH),
                                              new LocalizedString("(Seleccione todas las opciones que correspondan)",
                                                                  SPANISH)))
                        .type(QuestionType.MULTIPLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("A smart watch, a fitness band, connected goggles or headsets, safety-trackers, internet-connected accessories, internet-connected clothes or shoes"),
                                                                                  new LocalizedString("Une montre intelligente, un bracelet de fitness, des lunettes ou des casques connectés, des dispositifs de suivi de sécurité, des accessoires connectés, des vêtements ou des chaussures connectés",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Un reloj inteligente, una pulsera de actividad física, gafas o auriculares conectados, rastreadores de seguridad, accesorios conectados a Internet, ropa o zapatos conectados a Internet",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Internet-connected devices for monitoring blood pressure, sugar level, body weight (e.g. smart scales) or other internet-connected, devices for health and medical care"),
                                                                                  new LocalizedString("Appareils connectés à Internet pour surveiller la pression artérielle, le taux de sucre, le poids corporel (par exemple, balances intelligentes) ou autres appareils connectés pour la santé et les soins médicaux",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Dispositivos conectados a Internet para controlar la presión arterial, el nivel de azúcar y el peso corporal (por ejemplo, básculas inteligentes) u otros dispositivos conectados a Internet para la atención médica y de salud",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Toys connected to the internet, such as robot toys (including educational) or dolls"),
                                                                                  new LocalizedString("Jouets connectés à Internet, tels que des robots (y compris éducatifs) ou des poupées",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Juguetes conectados a Internet, como juguetes robóticos (incluidos los educativos) o muñecas",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("A car with built-in wireless internet connection"),
                                                                                  new LocalizedString("Une voiture avec connexion Internet sans fil intégrée",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Un coche con conexión inalámbrica a internet integrada",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("None of them"),
                                                                                  new LocalizedString("Aucun d'entre eux",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Ninguno de ellos",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Other"),
                                                                                  new LocalizedString("Autre",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Otros",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("6")
                        .dimensionName("health")
                        .indicatorCategory(List.of(new LocalizedString("Health"),
                                                   new LocalizedString("Santé",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Salud",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("In the last three months, how did it affect you if you spent more than four hours recreational screen time in a day?"),
                                          new LocalizedString("Au cours des 3 derniers mois, de quelle manière avez-vous été affecté(e) si vous passiez plus de quatre heures par jour de votre temps libre devant un écran ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos tres meses, ¿cómo te ha afectado pasar más de cuatro horas al día frente a la pantalla de forma recreativa?",
                                                              SPANISH)))
                        .footnote(List.of(new LocalizedString("<a href='https://iris.who.int/handle/10665/311664'>The World Health Organization (WHO) guidelines on physical activity and sedentary behaviour</a> recommend that 1-year-old infants should not have digital screen exposure; 2 to 4-year-olds should not have more than 1 hour per day of digital screen exposure; and 5 to 17-year-olds should not exceed 2 hours per day of recreational screen time."),
                                          new LocalizedString("<a href='https://iris.who.int/handle/10665/331751'>Les Lignes directrices de l’Organisation mondiale de la Santé (OMS) sur l’activité physique et la sédentarité</a> recommandent que les enfants de 1 an ne soient pas exposés aux écrans numériques, que les enfants de 2 à 4 ans ne soient pas exposés plus d'une heure par jour aux écrans numériques et que les enfants de 5 à 17 ans ne soient pas exposés plus de deux heures par jour aux écrans numériques à des fins récréatives.",
                                                              Locale.FRENCH),
                                          new LocalizedString("<a href='https://iris.who.int/handle/10665/311664'>Las directrices de la Organización Mundial de la Salud (OMS) sobre la actividad física y el comportamiento sedentario</a> recomiendan que los infantes de 1 año no deben tener exposición a pantallas digitales; los niños de 2 a 4 años no deben tener más de 1 hora por día de exposición a pantallas digitales; y los jóvenes de 5 a 17 años no deben exceder las 2 horas por día de tiempo de pantalla recreativo.",
                                                              SPANISH)))
                        .type(QuestionType.MULTIPLE_CHOICE)
                        .area(QuestionArea.SURVEY)
                        .style(QuestionStyle.VERTICAL)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("No effect"),
                                                                                  new LocalizedString("Aucun effet",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sin efecto",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Happy"),
                                                                                  new LocalizedString("Heureux(se)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Feliz",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Sad"),
                                                                                  new LocalizedString("Triste",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Triste",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Tired"),
                                                                                  new LocalizedString("Fatigué(e)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Cansado",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Nervous"),
                                                                                  new LocalizedString("Nerveux(se)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Nervioso",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Guilty"),
                                                                                  new LocalizedString("Coupable",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Culpable",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Distracted"),
                                                                                  new LocalizedString("Distrait(e)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Distraído",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Focused"),
                                                                                  new LocalizedString("Focalisé(e)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Centrado",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Productive"),
                                                                                  new LocalizedString("Productif(ve)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Productivo",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Not productive"),
                                                                                  new LocalizedString("Pas productif(ve)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No es productivo",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Other"),
                                                                                  new LocalizedString("Autre",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Otros",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("7")
                        .question(List.of(new LocalizedString("When you have most recently bought a mobile, smartphone, tablet or desktop computer, what did you consider?"),
                                          new LocalizedString("Lors d'un récent achat de téléphone portable, smartphone, tablette ou ordinateur de bureau, qu'avez-vous pris en compte ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("La última vez que compraste un móvil, un smartphone, una tableta o un ordenador de sobremesa, ¿qué te planteaste?",
                                                              SPANISH)))
                        .questionHint(List.of(new LocalizedString("Click on the items below to rank the following factors that matter most to you (1 = most important, 6 = least important)"),
                                              new LocalizedString("Cliquez sur les éléments ci-dessous pour les classer selon les facteurs qui comptent le plus pour vous (1 = le plus important, 6 = le moins important)",
                                                                  Locale.FRENCH),
                                              new LocalizedString("Haga clic en los elementos siguientes para clasificar los siguientes factores que son más importantes para usted (1 = más importante, 6 = menos importante)",
                                                                  SPANISH)))
                        .dimensionName("environmental-quality")
                        .indicatorCategory(List.of(new LocalizedString("Environmental quality"),
                                                   new LocalizedString("Qualité de l'environnement",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Calidad ambiental",
                                                                       SPANISH)))
                        .type(QuestionType.CHOICE_ORDERING)
                        .includeOther(true)
                        .otherMaxLength(255)
                        .area(QuestionArea.SURVEY)
                        .includeNotApplicable(true)
                        .includePreferNotToSay(true)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Price"),
                                                                                  new LocalizedString("Prix",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Precio",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Technical characteristics"),
                                                                                  new LocalizedString("Caractéristiques techniques",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Características técnicas",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Eco-design"),
                                                                                  new LocalizedString("Éco-conception",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Diseño ecológico",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Energy efficiency"),
                                                                                  new LocalizedString("Efficacité énergétique",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Eficiencia energética",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Possibility of extending the life span"),
                                                                                  new LocalizedString("Possibilité de prolonger la durée de vie",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Posibilidad de alargar la vida útil",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Take-back-scheme by manufacturer or seller"),
                                                                                  new LocalizedString("Programme de reprise par le fabricant ou le vendeur",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Plan de devolución por parte del fabricante o vendedor",
                                                                                                      SPANISH)))))
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("8")
                        .dimensionName("work-life-balance")
                        .indicatorCategory(List.of(new LocalizedString("Work-life balance"),
                                                   new LocalizedString("Équilibre vie professionnelle-vie privée",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Equilibrio entre la vida laboral y personal",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("Thinking about the past four weeks, have you done any work at home for your main job?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Au cours des 4 dernières semaines, avez-vous travaillé à la maison pour votre emploi principal ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("Pensando en las últimas cuatro semanas, ¿has hecho algún trabajo en casa para tu trabajo principal?",
                                                              SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .includeNotApplicable(true)
                        .responseOptions(ResponseOptionUtils.generateYesNoResponseOptions())
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("9")
                        .dimensionName("work-and-job-quality")
                        .indicatorCategory(List.of(new LocalizedString("Work and job quality"),
                                                   new LocalizedString("Travail et qualité de l'emploi",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Trabajo y calidad laboral",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("Do you regularly use a computer or any other electronic device (e.g. phone, tablet) in your work?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Utilisez-vous régulièrement un ordinateur ou tout autre appareil électronique (téléphone, tablette, etc.) dans le cadre de votre travail ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("¿Utiliza habitualmente un ordenador o cualquier otro dispositivo electrónico (por ejemplo, un teléfono, una tableta) en su trabajo?",
                                                              SPANISH)))
                        .style(QuestionStyle.VERTICAL)
                        .includeNotApplicable(true)
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(ResponseOptionUtils.generateYesNoResponseOptions())
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("10")
                        .question(List.of(new LocalizedString("In the last 12 months, did your employer offer any type of training to further develop information and communication technology (ICT)-related skills?"),
                                          new LocalizedString("Au cours des 12 derniers mois, votre employeur a-t-il proposé une formation quelconque pour développer davantage les compétences liées aux technologies de l'information et de la communication (TIC) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 12 meses, ¿su empresa ofreció algún tipo de formación para seguir desarrollando las habilidades relacionadas con las tecnologías de la información y la comunicación (TIC)?",
                                                              SPANISH)))
                        .dimensionName("knowledge-and-skills")
                        .indicatorCategory(List.of(new LocalizedString("Knowledge and skills"),
                                                   new LocalizedString("Connaissances et compétences",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Conocimientos y habilidades",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(ResponseOptionUtils.generateYesNoResponseOptions())
                        .includeNotApplicable(true)
                        .build(),

                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("11")
                        .question(List.of(new LocalizedString("In the last 12 months, have you done any training to improve your skills for working with AI (e.g. to answer questions or create content like text, images, programming code, or videos, etc.)?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Au cours des 12 derniers mois, avez-vous suivi une formation visant à améliorer vos compétences pour travailler avec l’IA (par exemple pour répondre à des questions ou créer du contenu tel que du texte, des images, du code de programmation ou des vidéos, etc.) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 12 meses, ¿ha realizado alguna formación para mejorar sus habilidades para trabajar con la IA (por ejemplo, para responder preguntas o crear contenido como texto, imágenes, código de programación, vídeos, etc.)?",
                                                              SPANISH)))
                        .dimensionName("knowledge-and-skills")
                        .indicatorCategory(List.of(new LocalizedString("Knowledge and skills"),
                                                   new LocalizedString("Connaissances et compétences",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Conocimientos y habilidades",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Yes"),
                                                                                  new LocalizedString("Oui, tout à fait",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Yes, but it was not helpful"),
                                                                                  new LocalizedString("Oui, mais cela n'a pas été utile",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí, pero no fue útil",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("No"),
                                                                                  new LocalizedString("Non",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No",
                                                                                                      SPANISH)))))
                        .includeNotApplicable(true)
                        .includePreferNotToSay(true)
                        .build(),

                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("12")
                        .question(List.of(new LocalizedString("In the next year, do you plan to undertake any training to familiarise yourself with AI (e.g. to answer questions or create content like text, images, programming code, or videos, etc.)?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Au cours des 12 prochains mois, prévoyez-vous de suivre une formation pour vous familiariser avec l'IA (par exemple pour répondre à des questions ou créer du contenu tel que du texte, des images, du code de programmation ou des vidéos, etc.) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("El año que viene, ¿planeas realizar alguna formación para familiarizarte con la IA (por ejemplo, para responder preguntas o crear contenido como texto, imágenes, código de programación o vídeos, etc.)?",
                                                              SPANISH)))
                        .dimensionName("knowledge-and-skills")
                        .indicatorCategory(List.of(new LocalizedString("Knowledge and skills"),
                                                   new LocalizedString("Connaissances et compétences",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Conocimientos y habilidades",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Yes"),
                                                                                  new LocalizedString("Oui, complètement",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Maybe"),
                                                                                  new LocalizedString("Peut-être",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Tal vez",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("No"),
                                                                                  new LocalizedString("Non",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("13")
                        .question(List.of(new LocalizedString("In the last 12 months, have you experienced any of these online threats"),
                                          new LocalizedString("Au cours des 12 derniers mois, avez-vous été confronté(e) à l'une de ces menaces en ligne ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 12 meses, ¿ha sufrido alguna de estas amenazas en línea",
                                                              SPANISH)))
                        .questionHint(List.of(new LocalizedString("(Select all that apply)"),
                                              new LocalizedString("(Sélectionnez toutes les réponses qui s'appliquent)",
                                                                  Locale.FRENCH),
                                              new LocalizedString("(Seleccione todas las opciones que correspondan)",
                                                                  SPANISH)))
                        .dimensionName("personal-safety")
                        .indicatorCategory(List.of(new LocalizedString("Personal safety"),
                                                   new LocalizedString("Sécurité personnelle",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Seguridad personal",
                                                                       SPANISH)))
                        .type(QuestionType.MULTIPLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Receiving fraudulent message or phone call"),
                                                                                  new LocalizedString("Recevoir un message ou un appel téléphonique frauduleux",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Recibir mensajes o llamadas telefónicas fraudulentas",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Cyber-attack preventing access to computer, logins or payment information"),
                                                                                  new LocalizedString("Cyberattaque empêchant l'accès à l'ordinateur, aux identifiants ou aux informations de paiement",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Ciberataque que impide el acceso a la computadora, los inicios de sesión o la información de pago",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Discovering malicious software or viruses"),
                                                                                  new LocalizedString("Découverte de logiciels malveillants ou de virus",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Detección de software o virus maliciosos",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Having social network, cloud or email account hacked"),
                                                                                  new LocalizedString("Avoir un réseau social, un compte cloud ou un compte de messagerie piraté",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Tener una red social, una nube o una cuenta de correo electrónico pirateada",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Being asked for a payment in return for getting back control of a device"),
                                                                                  new LocalizedString("Être invité(e) à payer en échange de la reprise du contrôle d'un appareil",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Que te pidan un pago a cambio de recuperar el control de un dispositivo",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Theft or identity impersonation"),
                                                                                  new LocalizedString("Vol ou usurpation d'identité",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Robo o suplantación de identidad",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Online fraud where goods purchased were not delivered"),
                                                                                  new LocalizedString("Fraude en ligne où les biens achetés n'ont pas été livrés",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Fraude en línea en el que los productos comprados no se entregaron",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Being a victim of bank card or online banking fraud"),
                                                                                  new LocalizedString("Être victime d'une fraude bancaire en ligne ou par carte bancaire",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Ser víctima de un fraude bancario con tarjeta bancaria o en línea",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Being approached by a stranger online"),
                                                                                  new LocalizedString("Être approché(e) par un inconnu en ligne",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Ser abordado por un extraño en línea",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Being a victim of hate-speech or other form of harassment online"),
                                                                                  new LocalizedString("Être victime d'un discours de haine ou d'une autre forme de harcèlement en ligne",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Ser víctima de incitación al odio u otra forma de acoso en línea",
                                                                                                      SPANISH)))))
                        .includeNotApplicable(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("14")
                        .question(List.of(new LocalizedString("In the last 12 months, have you used the official government websites for searching information, accessing public records, using online government services, accessing forms or applications, participating in online government events or surveys, and other tasks in public interest?"),
                                          new LocalizedString("Au cours des 12 derniers mois, avez-vous utilisé les sites Web officiels du gouvernement pour rechercher des informations, accéder à des archives publiques, utiliser des services en ligne, accéder à des formulaires ou à des applications, participer à des événements ou à des enquêtes en ligne, et pour d'autres tâches d'intérêt public ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 12 meses, ¿ha utilizado los sitios web oficiales del gobierno para buscar información, acceder a los registros públicos, utilizar los servicios gubernamentales en línea, acceder a formularios o solicitudes, participar en eventos o encuestas gubernamentales en línea y realizar otras tareas de interés público?",
                                                              SPANISH)))
                        .dimensionName("civic-engagement")
                        .indicatorCategory(List.of(new LocalizedString("Civic engagement and trust"),
                                                   new LocalizedString("Engagement civique",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Compromiso cívico y confianza",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.VERTICAL)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Yes, frequently (more than once a month)"),
                                                                                  new LocalizedString("Oui, souvent (plus d’une fois par mois)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí, con frecuencia (más de una vez al mes)",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Yes, occasionally (more than once every three months but not every month)"),
                                                                                  new LocalizedString("Oui, de temps en temps (plus d'une fois en 3 mois, mais pas tous les mois)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí, de vez en cuando (más de una vez cada tres meses, pero no todos los meses)",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Yes, but rarely (once every six months)"),
                                                                                  new LocalizedString("Oui, mais rarement (une fois tous les 6 mois)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí, pero en raras ocasiones (una vez cada seis meses)",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("No, never"),
                                                                                  new LocalizedString("Non, jamais",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No, nunca",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("15")
                        .question(List.of(new LocalizedString("In the last 3 months, how often did you use the following social networking sites or apps?"),

                                          new LocalizedString("Au cours des 3 derniers mois, à quelle fréquence avez-vous utilisé les sites ou applications de réseaux sociaux suivants ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 3 meses, ¿con qué frecuencia ha utilizado los siguientes sitios o aplicaciones de redes sociales?",
                                                              SPANISH)))
                        .dimensionName("social-connections")
                        .indicatorCategory(List.of(new LocalizedString("Social connections"),
                                                   new LocalizedString("Liens sociaux",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Conexiones sociales",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE_MATRIX)
                        .area(QuestionArea.SURVEY)
                        .responseOptions(ResponseOptionUtils.generateFrequencyResponseOptions3M())
                        .matrixSubQuestions(Arrays.asList(MatrixSubQuestion
                                                                  .builder()
                                                                  .id("1")
                                                                  .question(List.of(new LocalizedString("WhatsApp")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("2")
                                                                  .question(List.of(new LocalizedString("Facebook")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("3")
                                                                  .question(List.of(new LocalizedString("X")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("4")
                                                                  .question(List.of(new LocalizedString("Instagram")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("5")
                                                                  .question(List.of(new LocalizedString("Viber")))
                                                                  .build(),

                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("6")
                                                                  .question(List.of(new LocalizedString("Telegram"),
                                                                                    new LocalizedString("Telegrama",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("7")
                                                                  .question(List.of(new LocalizedString("LinkedIn")))
                                                                  .build(),

                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("8")
                                                                  .question(List.of(new LocalizedString("YouTube")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("9")
                                                                  .question(List.of(new LocalizedString("Snapchat")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("10")
                                                                  .question(List.of(new LocalizedString("Dating apps"),
                                                                                    new LocalizedString("Applications de rencontre",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("Aplicaciones de citas",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("11")
                                                                  .question(List.of(new LocalizedString("TikTok")))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("12")
                                                                  .question(List.of(new LocalizedString("Other"),
                                                                                    new LocalizedString("Autre",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("Otros",
                                                                                                        SPANISH)))
                                                                  .build()))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("16")
                        .question(List.of(new LocalizedString("Think now of your contact with all of your family members and close friends. How much of it is through text messages, mobile phones, or other communication devices that use the Internet?"),

                                          new LocalizedString("Pensez maintenant à vos contacts avec tous les membres de votre famille et avec vos amis proches. Dans quelle mesure s'effectuent-ils via SMS, téléphone portable ou autres appareils de communication utilisant Internet ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("Piensa ahora en el contacto que has tenido con todos los miembros de tu familia y amigos cercanos. ¿Cuánto se produce a través de mensajes de texto, teléfonos móviles u otros dispositivos de comunicación que utilizan Internet?",
                                                              SPANISH)))
                        .dimensionName("social-connections")
                        .indicatorCategory(List.of(new LocalizedString("Social connections"),
                                                   new LocalizedString("Liens sociaux",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Conexiones sociales",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.SURVEY)
                        .style(QuestionStyle.VERTICAL)
                        .includePreferNotToSay(true)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("All or almost all of it"),
                                                                                  new LocalizedString("Tout ou presque",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Todo o casi todo",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Most of it"),
                                                                                  new LocalizedString("La plus grande partie",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("La mayor parte",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("About half of it"),
                                                                                  new LocalizedString("Environ la moitié",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Aproximadamente la mitad",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Some of it"),
                                                                                  new LocalizedString("Une partie",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Algo de eso",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("None or almost none of it"),
                                                                                  new LocalizedString("Rien ou presque",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Nada o casi nada",
                                                                                                      SPANISH)))))
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("17")
                        .question(List.of(new LocalizedString("In the last 3 months, have technological means improved or worsened communication with family and friends?"),

                                          new LocalizedString("Au cours des 3 derniers mois, les moyens technologiques ont-ils amélioré ou aggravé la communication avec votre famille et vos amis ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 3 meses, ¿los medios tecnológicos han mejorado o mejorado la comunicación con familiares y amigos?",
                                                              SPANISH)))
                        .dimensionName("social-connections")
                        .indicatorCategory(List.of(new LocalizedString("Social connections"),
                                                   new LocalizedString("Liens sociaux",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Conexiones sociales",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.SURVEY)
                        .style(QuestionStyle.VERTICAL)
                        .includePreferNotToSay(true)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Improved it"),
                                                                                  new LocalizedString("Amélioré",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Lo he mejorado",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Worsened it"),
                                                                                  new LocalizedString("Aggravé",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Lo empeoró",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("No effect on it"),
                                                                                  new LocalizedString("Aucun effet sur celui-ci",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No tiene ningún efecto sobre él",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("No family and/or friends"),
                                                                                  new LocalizedString("Pas de famille ou d'amis",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sin familia y/o amigos",
                                                                                                      SPANISH)))))
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("18")
                        .question(List.of(new LocalizedString("In the last 3 months, have you used any generative AI tools (e.g. to answer questions or create content like text, images, programming code, or videos)?"),
                                          new LocalizedString("Au cours des 3 derniers mois, avez-vous utilisé des outils d'IA générative (par exemple pour répondre à des questions ou créer du contenu tel que du texte, des images, du code de programmation ou des vidéos, etc.) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los últimos 3 meses, ¿ha utilizado alguna herramienta de inteligencia artificial generativa (por ejemplo, para responder preguntas o crear contenido como texto, imágenes, código de programación o vídeos)?",
                                                              SPANISH)))
                        .dimensionName("work-and-job-quality")
                        .indicatorCategory(List.of(new LocalizedString("Work and job quality"),
                                                   new LocalizedString("Travail et qualité de l'emploi",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Trabajo y calidad laboral",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .style(QuestionStyle.CIRCLE)
                        .area(QuestionArea.SURVEY)
                        .calculateMedian(true)
                        .responseOptions(ResponseOptionUtils.generate11GradeResponseOptions(List.of(new LocalizedString("Not at all"),
                                                                                                    new LocalizedString("Jamais",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("nada",
                                                                                                                        SPANISH)),
                                                                                            List.of(new LocalizedString("Very much so"),
                                                                                                    new LocalizedString("Très souvent",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("Mucho",
                                                                                                                        SPANISH))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("19")
                        .question(List.of(new LocalizedString("In the next 5 years, how much do you foresee your job will be influenced by generative AI tools (e.g. to answer questions or create content like text, images, programming code, or videos)?"),
                                          new LocalizedString("Au cours des 5 prochaines années, dans quelle mesure pensez-vous que votre travail sera influencé par les outils d'IA génératifs (par exemple pour répondre à des questions ou créer du contenu tel que du texte, des images, du code de programmation ou des vidéos, etc.) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En los próximos 5 años, ¿en qué medida crees que influirán en tu trabajo las herramientas de IA generativa (por ejemplo, para responder preguntas o crear contenido como texto, imágenes, código de programación o vídeos)?",
                                                              SPANISH)))
                        .style(QuestionStyle.CIRCLE)
                        .dimensionName("work-and-job-quality")
                        .indicatorCategory(List.of(new LocalizedString("Work and job quality"),
                                                   new LocalizedString("Travail et qualité de l'emploi",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Trabajo y calidad laboral",
                                                                       SPANISH)))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.SURVEY)
                        .calculateMedian(true)
                        .responseOptions(ResponseOptionUtils.generate11GradeResponseOptions(List.of(new LocalizedString("Not at all"),
                                                                                                    new LocalizedString("Jamais",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("nada",
                                                                                                                        SPANISH)),
                                                                                            List.of(new LocalizedString("Very much so"),
                                                                                                    new LocalizedString("Très souvent",
                                                                                                                        Locale.FRENCH),
                                                                                                    new LocalizedString("Mucho",
                                                                                                                        SPANISH))))
                        .includePreferNotToSay(true)
                        .build(),

                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("20")
                        .type(QuestionType.SINGLE_CHOICE_MATRIX)
                        .area(QuestionArea.SURVEY)
                        .dimensionName("work-and-job-quality")
                        .indicatorCategory(List.of(new LocalizedString("Work and job quality"),
                                                   new LocalizedString("Travail et qualité de l'emploi",
                                                                       Locale.FRENCH),
                                                   new LocalizedString("Trabajo y calidad laboral",
                                                                       SPANISH)))
                        .question(List.of(new LocalizedString("If you used AI in the last 3 months (e.g. to answer questions or create content like text, images, programming code, or videos, etc.), would you say:"),
                                          new LocalizedString("Si vous avez utilisé l'IA au cours des 3 derniers mois (par exemple pour répondre à des questions ou créer du contenu tel que du texte, des images, du code de programmation ou des vidéos, etc.), diriez-vous que :",
                                                              Locale.FRENCH),
                                          new LocalizedString("Si has utilizado la IA en los últimos 3 meses (por ejemplo, para responder a preguntas o crear contenido como texto, imágenes, código de programación o vídeos, etc.), dirías:",
                                                              SPANISH)))
                        .matrixSubQuestions(Arrays.asList(MatrixSubQuestion
                                                                  .builder()
                                                                  .id("1")
                                                                  .question(List.of(new LocalizedString("It was useful"),
                                                                                    new LocalizedString("C'était utile ?",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("Fue útil",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("2")
                                                                  .question(List.of(new LocalizedString("It was trustworthy"),
                                                                                    new LocalizedString("C'était digne de confiance ?",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("Era digno de confianza",
                                                                                                        SPANISH)))
                                                                  .build(),
                                                          MatrixSubQuestion
                                                                  .builder()
                                                                  .id("3")
                                                                  .question(List.of(new LocalizedString("It was ethical (e.g. respected non-discrimination, freedom of expression, dignity)"),
                                                                                    new LocalizedString("C'était éthique (par exemple respect de la non-discrimination, de la liberté d'expression, de la dignité) ?",
                                                                                                        Locale.FRENCH),
                                                                                    new LocalizedString("Era ético (por ejemplo, respetaba la no discriminación, la libertad de expresión, la dignidad)",
                                                                                                        SPANISH)))
                                                                  .build()))
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Yes, completely"),
                                                                                  new LocalizedString("Oui, complètement",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí, completamente",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Yes, to some extent"),
                                                                                  new LocalizedString("Oui, dans une certaine mesure",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Sí, hasta cierto punto",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Not at all"),
                                                                                  new LocalizedString("Pas du tout",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No, en absoluto",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("I don't know"),
                                                                                  new LocalizedString("Je ne sais pas",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("No lo sé",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build());
    }

    public List<SurveyQuestion> getProfileQuestions() {
        var SPANISH = ResponseOptionUtils.SPANISH;
        return List.of(
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_1")
                        .question(List.of(new LocalizedString("Your gender:",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Quel est votre sexe :",
                                                              Locale.FRENCH),
                                          new LocalizedString("Tu género:",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Male"),
                                                                                  new LocalizedString("Homme",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Masculino",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Female"),
                                                                                  new LocalizedString("Femme",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Mujer",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .includeOther(true)
                        .otherMaxLength(100)
                        .otherOptionHint(List.of(new LocalizedString("Type your gender:"),
                                                 new LocalizedString("Tapez votre sexe:",
                                                                     Locale.FRENCH),
                                                 new LocalizedString("entrada de texto",
                                                                     SPANISH)))
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_2")
                        .question(List.of(new LocalizedString("Your age:"),
                                          new LocalizedString("Quel est votre âge :",
                                                              Locale.FRENCH),
                                          new LocalizedString("Tu edad:",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption("<18"),
                                                       new ResponseOption("18-25"),
                                                       new ResponseOption("26-35"),
                                                       new ResponseOption("36-45"),
                                                       new ResponseOption("46-55"),
                                                       new ResponseOption("56-65"),
                                                       new ResponseOption(">65")))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_3")
                        .question(List.of(new LocalizedString("In which country do you live?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Dans quel pays vivez-vous ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("¿En qué país vive?",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(ResponseOptionUtils.generateCountryResponseOptions())
                        .sortResponseOptionsForLocale(true)
                        .includePreferNotToSay(true)
                        .includeOther(true)
                        .otherMaxLength(100)
                        .build(),

                /*--------------------------------------------------------------------------------------------------------------------------------------------*/

                SurveyQuestion
                        .builder()
                        .id("profile_4")
                        .question(List.of(new LocalizedString("Your employment:",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Quel est votre emploi :",
                                                              Locale.FRENCH),
                                          new LocalizedString("Su empleo:",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Permanent worker"),
                                                                                  new LocalizedString("Travailleur permanent",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Trabajador permanente",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Temporary worker"),
                                                                                  new LocalizedString("Travailleur temporaire",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Trabajador temporal",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Self-employed"),
                                                                                  new LocalizedString("Travailleur indépendant",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Trabajador autónomo",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Unemployed"),
                                                                                  new LocalizedString("Chômeurs",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Desempleado",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Student"),
                                                                                  new LocalizedString("Étudiant",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Estudiante",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Retired"),
                                                                                  new LocalizedString("Retraité",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Retirado",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_5")
                        .question(List.of(new LocalizedString("Your education:"),
                                          new LocalizedString("Quelle est votre formation :",
                                                              Locale.FRENCH),
                                          new LocalizedString("Su educación:",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Below upper-secondary (e.g. completing middle school or junior high school)"),
                                                                                  new LocalizedString("Niveau inférieur au deuxième cycle de l'enseignement secondaire (par exemple, fin de l'école primaire ou du collège)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Por debajo del nivel secundario superior (por ejemplo, terminar la escuela secundaria o el primer ciclo de secundaria)",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Upper secondary (e.g. completing high school, A-level education or vocational training)"),
                                                                                  new LocalizedString("Second cycle de l'enseignement secondaire (par exemple, fin du lycée ou formation professionnelle)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Secundaria superior (por ejemplo, completar la escuela secundaria, la educación de nivel A o la formación profesional)",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Tertiary education (e.g. completing university-level bachelor, master or doctorate degrees)"),
                                                                                  new LocalizedString("Enseignement supérieur (par exemple, obtention d'une licence, d'un master ou d'un doctorat)",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Educación terciaria (por ejemplo, completar títulos de licenciatura, maestría o doctorado de nivel universitario)",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("I have earned complementary training and skills certificate(s)."),
                                                                                  new LocalizedString("J'ai suivi une ou plusieurs formations et obtenu des certificats de compétences complémentaires",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("He obtenido certificados de formación y habilidades complementarias.",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Other"),
                                                                                  new LocalizedString("Autre",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Otros",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),




                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_6")
                        .question(List.of(new LocalizedString("In the past week, how many hours did you on average spend on screens per day - for PERSONAL USE (including on your personal computer, laptop, tablet, mobile phone, television or gaming console)?"),
                                          new LocalizedString("Au cours de la dernière semaine, combien d'heures par jour avez-vous passées en moyenne sur des écrans, pour UN USAGE PERSONNEL (y compris sur votre ordinateur personnel, ordinateur portable, tablette, téléphone portable, télévision ou console de jeu) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("La semana pasada, ¿cuántas horas pasó de media al día frente a las pantallas, para USO PERSONAL (por ejemplo, en su ordenador personal, portátil, tableta, teléfono móvil, televisor o consola de videojuegos)?",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(ResponseOptionUtils.generate1To5HoursResponseOptions())
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_7")
                        .question(List.of(new LocalizedString("In the past week, how many hours did you on average spend on screens per day - for PROFESSIONAL USE (including on your work computer, laptop, tablet or mobile phone)?"),
                                          new LocalizedString("Au cours de la dernière semaine, combien d'heures par jour avez-vous passées en moyenne sur des écrans, pour un USAGE PROFESSIONNEL (y compris sur votre ordinateur de travail, ordinateur portable, tablette ou téléphone portable) ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("La semana pasada, ¿cuántas horas pasaste en promedio frente a pantallas por día, para USO PROFESIONAL (incluso en tu ordenador de trabajo, portátil, tableta o teléfono móvil)?",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(ResponseOptionUtils.generate1To5HoursResponseOptions())
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_8")
                        .question(List.of(new LocalizedString("Your computer proficiency:"),
                                          new LocalizedString("Quelles sont vos compétences informatiques ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("Tu dominio de la informática:",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("Very advanced"),
                                                                                  new LocalizedString("Très avancées",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Muy avanzado",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Above average"),
                                                                                  new LocalizedString("Au dessus de la moyenne",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Por encima de la media",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Average"),
                                                                                  new LocalizedString("Moyennes",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Promedio",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Very basic"),
                                                                                  new LocalizedString("Très basiques",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Muy básico",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("Non-computer user"),
                                                                                  new LocalizedString("Je n'utilise pas d'ordinateur",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Usuario que no es un usuario de ordenador",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_9")
                        .question(List.of(new LocalizedString("In the past week, how many hours of actual sleep did you get at night? (This may be different than the number of hours you spent in bed.)"),
                                          new LocalizedString("Au cours de la dernière semaine, combien d'heures de sommeil avez-vous réellement dormi par nuit ? (Ce nombre peut être différent du nombre d'heures que vous avez passées au lit)",
                                                              Locale.FRENCH),
                                          new LocalizedString("La semana pasada, ¿cuántas horas de sueño real durmió por la noche? (Esto puede ser diferente a la cantidad de horas que pasó en cama).",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption(List.of(new LocalizedString("4 or less"),
                                                                                  new LocalizedString("4 heures ou moins",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("4 o menos",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("5-6 hours"),
                                                                                  new LocalizedString("5 à 6 heures",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("5-6 horas",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("7-8 hours"),
                                                                                  new LocalizedString("7 à 8 heures",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("7-8 horas",
                                                                                                      SPANISH))),
                                                       new ResponseOption(List.of(new LocalizedString("9 or more hours"),
                                                                                  new LocalizedString("9 heures ou plus",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("9 horas o más",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_10")
                        .question(List.of(new LocalizedString("In the past week, how many times have you walked continuously, for at least 10 minutes, for recreation, exercise or to get to or from places?"),
                                          new LocalizedString("Au cours de la semaine dernière, combien de fois avez-vous marché pendant au moins 10 minutes sans interruption, pour vous détendre, faire de l'exercice ou vous rendre à un endroit ou en revenir ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("En la última semana, ¿cuántas veces caminó de forma continua, durante al menos 10 minutos, con fines recreativos, para hacer ejercicio o para ir o volver de un lugar?",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption("0",
                                                                          List.of(new LocalizedString("None"),
                                                                                  new LocalizedString("Jamais",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Ninguna",
                                                                                                      SPANISH))),
                                                       new ResponseOption("1"),
                                                       new ResponseOption("2"),
                                                       new ResponseOption("3"),
                                                       new ResponseOption("4"),
                                                       new ResponseOption("5"),
                                                       new ResponseOption("6"),
                                                       new ResponseOption("7"),
                                                       new ResponseOption("8"),
                                                       new ResponseOption("9"),
                                                       new ResponseOption("10",
                                                                          List.of(new LocalizedString("Ten time or more"),
                                                                                  new LocalizedString("Dix fois ou plus",
                                                                                                      Locale.FRENCH),
                                                                                  new LocalizedString("Diez veces o más",
                                                                                                      SPANISH)))))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_11")
                        .question(List.of(new LocalizedString("A household may have different sources of income and more than one household member may contribute to it. Thinking of your household's total income, is your household able to make ends meet, namely, to pay for its usual necessary expenses?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Un ménage peut avoir différentes sources de revenus et plus d'un membre du foyer peut y contribuer. Compte tenu du revenu total de votre ménage, votre foyer est-il en mesure de joindre les deux bouts, c'est-à -dire de payer les dépenses nécessaires habituelles ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("Un hogar puede tener diferentes fuentes de ingresos y más de un miembro del hogar puede contribuir a ello. Teniendo en cuenta los ingresos totales de su hogar, ¿puede su hogar llegar a fin de mes, es decir, para pagar los gastos necesarios habituales?",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .questionHint(List.of(new LocalizedString("Please answer on a scale of 1 (with great difficulty) to 6 (very easily)."),
                                              new LocalizedString("Veuillez répondre sur une échelle de 1 (très difficilement) à 6 (très aisément).",
                                                                  Locale.FRENCH),
                                              new LocalizedString("Responda en una escala del 1 (con mucha dificultad) al 6 (con mucha facilidad).",
                                                                  SPANISH)))
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .type(QuestionType.SINGLE_CHOICE)
                        .area(QuestionArea.PROFILE)
                        .responseOptions(Arrays.asList(new ResponseOption("1"),
                                                       new ResponseOption("2"),
                                                       new ResponseOption("3"),
                                                       new ResponseOption("4"),
                                                       new ResponseOption("5"),
                                                       new ResponseOption("6")))
                        .includePreferNotToSay(true)
                        .build(),
                /*--------------------------------------------------------------------------------------------------------------------------------------------*/
                SurveyQuestion
                        .builder()
                        .id("profile_12")
                        .question(List.of(new LocalizedString("This survey is meant to help better understand people’s digital behaviours and experiences. With this in mind, are there any other aspects that you think the survey should have focused on?",
                                                              Locale.ENGLISH),
                                          new LocalizedString("Cette enquête vise à mieux comprendre les comportements et les expériences numériques des utilisateurs. Dans cette optique, y a-t-il d'autres aspects sur lesquels vous pensez que l'enquête aurait dû se concentrer ?",
                                                              Locale.FRENCH),
                                          new LocalizedString("El objetivo de esta encuesta es ayudar a comprender mejor los comportamientos y experiencias digitales de las personas. Teniendo esto en cuenta, ¿hay otros aspectos en los que crees que debería haberse centrado la encuesta?",
                                                              SPANISH)))
                        .dimensionName("profile")
                        .questionHint(List.of(new LocalizedString("Please enter your answer..."),
                                              new LocalizedString("Veuillez saisir votre réponse :",
                                                                  Locale.FRENCH),
                                              new LocalizedString("Introduzca su respuesta:",
                                                                  SPANISH)))
                        .type(QuestionType.FREE_TEXT)
                        .textAnswerMaxLength(500)
                        .area(QuestionArea.PROFILE)
                        .indicatorCategory(List.of(new LocalizedString("")))
                        .responseOptions(List.of())
                        .build()

        );

    }

    public Optional<SurveyQuestion> getSurveyQuestionById(String id) {
        return getSurveyQuestions()
                .stream()
                .filter(question -> question
                        .getId()
                        .equals(id))
                .findFirst();
    }

    public Optional<SurveyQuestion> getProfileQuestionById(String id) {
        return getProfileQuestions()
                .stream()
                .filter(question -> question
                        .getId()
                        .equals(id))
                .findFirst();
    }
}
