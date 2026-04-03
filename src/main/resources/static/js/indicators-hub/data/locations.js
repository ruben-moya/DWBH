const locations = [
    {"code": "ARG", "en": "Argentina", "fr": "Argentine", "es": "Argentina"},
    {"code": "AUS", "en": "Australia", "fr": "Australie", "es": "Australia"},
    {"code": "AUT", "en": "Austria", "fr": "Autriche", "es": "Austria"},
    {"code": "BEL", "en": "Belgium", "fr": "Belgique", "es": "Bélgica"},
    {"code": "BRA", "en": "Brazil", "fr": "Brésil", "es": "Brasil"},
    {"code": "CAN", "en": "Canada", "fr": "Canada", "es": "Canadá"},
    {"code": "CHE", "en": "Switzerland", "fr": "Suisse", "es": "Suiza"},
    {"code": "CHL", "en": "Chile", "fr": "Chili", "es": "Chile"},
    {"code": "CHN", "en": "China", "fr": "République populaire de Chine", "es": "China"},
    {"code": "COL", "en": "Colombia", "fr": "Colombie", "es": "Colombia"},
    {"code": "CRI", "en": "Costa Rica", "fr": "Costa Rica", "es": "Costa Rica"},
    {"code": "CZE", "en": "Czechia", "fr": "Tchéquie", "es": "Chequia"},
    {"code": "DEU", "en": "Germany", "fr": "Allemagne", "es": "Alemania"},
    {"code": "DNK", "en": "Denmark", "fr": "Danemark", "es": "Dinamarca"},
    {"code": "ESP", "en": "Spain", "fr": "Espagne", "es": "España"},
    {"code": "EST", "en": "Estonia", "fr": "Estonie", "es": "Estonia"},
    {"code": "FIN", "en": "Finland", "fr": "Finlande", "es": "Finlandia"},
    {"code": "FRA", "en": "France", "fr": "France", "es": "Francia"},
    {"code": "GBR", "en": "United Kingdom", "fr": "Royaume-Uni", "es": "Reino Unido"},
    {"code": "GRC", "en": "Greece", "fr": "Grèce", "es": "Grecia"},
    {"code": "HKG", "en": "Hong Kong (China)", "fr": "Hong Kong (Chine)", "es": "Hong Kong (China)"},
    {"code": "HUN", "en": "Hungary", "fr": "Hongrie", "es": "Hungría"},
    {"code": "IDN", "en": "Indonesia", "fr": "Indonésie", "es": "Indonesia"},
    {"code": "IND", "en": "India", "fr": "Inde", "es": "India"},
    {"code": "IRL", "en": "Ireland", "fr": "Irlande", "es": "Irlanda"},
    {"code": "ISL", "en": "Iceland", "fr": "Islande", "es": "Islandia"},
    {"code": "ISR", "en": "Israel", "fr": "Israël", "es": "Israel"},
    {"code": "ITA", "en": "Italy", "fr": "Italie", "es": "Italia"},
    {"code": "JPN", "en": "Japan", "fr": "Japon", "es": "Japón"},
    {"code": "KOR", "en": "Korea", "fr": "Corée", "es": "Corea"},
    {"code": "LTU", "en": "Lithuania", "fr": "Lituanie", "es": "Lituania"},
    {"code": "LUX", "en": "Luxembourg", "fr": "Luxembourg", "es": "Luxemburgo"},
    {"code": "LVA", "en": "Latvia", "fr": "Lettonie", "es": "Letonia"},
    {"code": "MAC", "en": "Macao (China)", "fr": "Macao (Chine)", "es": "Macao (China)"},
    {"code": "MEX", "en": "Mexico", "fr": "Mexique", "es": "México"},
    {"code": "NLD", "en": "Netherlands", "fr": "Pays-Bas", "es": "Países Bajos"},
    {"code": "NOR", "en": "Norway", "fr": "Norvège", "es": "Noruega"},
    {"code": "NZL", "en": "New Zealand", "fr": "Nouvelle-Zélande", "es": "Nueva Zelanda"},
    {"code": "POL", "en": "Poland", "fr": "Pologne", "es": "Polonia"},
    {"code": "PRT", "en": "Portugal", "fr": "Portugal", "es": "Portugal"},
    {"code": "RUS", "en": "Russia", "fr": "Russie", "es": "Rusia"},
    {"code": "SAU", "en": "Saudi Arabia", "fr": "Arabie Saoudite", "es": "Arabia Saudita"},
    {"code": "SVK", "en": "Slovak Republic", "fr": "République slovaque", "es": "República Eslovaca"},
    {"code": "SVN", "en": "Slovenia", "fr": "Slovénie", "es": "Eslovenia"},
    {"code": "SWE", "en": "Sweden", "fr": "Suède", "es": "Suecia"},
    {"code": "TUR", "en": "Türkiye", "fr": "Türkiye", "es": "Turquía"},
    {"code": "USA", "en": "United States", "fr": "États-Unis", "es": "Estados Unidos"},
    {"code": "ZAF", "en": "South Africa", "fr": "Afrique du Sud", "es": "Sudáfrica"}
]

export function getCountryName(code, locale) {
    if (!code) {
        return code;
    }
    const locationData = locations.find(location => location.code === code);
    if (!locationData) {
        console.error(`Location with code ${code} not found`);
    }
    return locationData ? locationData[locale] : code;
}

export function getCountriesSortedByName(locale) {
    return locations.sort((a, b) => a[locale].localeCompare(b[locale]));
}