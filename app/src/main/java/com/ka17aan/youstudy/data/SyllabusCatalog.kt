package com.ka17aan.youstudy.data

data class SyllabusChapter(
    val id: String,
    val className: String,
    val board: String,
    val subject: String,
    val chapterName: String,
    val weightageNote: String
)

data class FormulaItem(
    val title: String,
    val formula: String,
    val explanation: String,
    val subject: String,
    val chapter: String,
    val className: String
)

data class QuizItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val targetClass: String,
    val chapter: String
)

object SyllabusCatalog {

    val chapters = listOf(
        // ================= CLASS 10 MATHEMATICS =================
        SyllabusChapter("10_m1", "Class 10", "BOTH", "Mathematics", "1. Real Numbers", "Euclid's Lemma (BSEB) & Fundamental Theorem of Arithmetic"),
        SyllabusChapter("10_m2", "Class 10", "BOTH", "Mathematics", "2. Polynomials", "Zeroes of a Polynomial & Coefficient Relationship"),
        SyllabusChapter("10_m3", "Class 10", "BOTH", "Mathematics", "3. Pair of Linear Equations in Two Variables", "Graphical, Substitution & Elimination Methods"),
        SyllabusChapter("10_m4", "Class 10", "BOTH", "Mathematics", "4. Quadratic Equations", "Factorisation, Quadratic Formula & Discriminant"),
        SyllabusChapter("10_m5", "Class 10", "BOTH", "Mathematics", "5. Arithmetic Progressions", "nth Term & Sum of First n Terms"),
        SyllabusChapter("10_m6", "Class 10", "BOTH", "Mathematics", "6. Triangles", "Thales / BPT Theorem & Similarity Criteria"),
        SyllabusChapter("10_m7", "Class 10", "BOTH", "Mathematics", "7. Coordinate Geometry", "Distance Formula & Section Formula"),
        SyllabusChapter("10_m8", "Class 10", "BOTH", "Mathematics", "8. Introduction to Trigonometry", "Trig Ratios & Fundamental Identities"),
        SyllabusChapter("10_m9", "Class 10", "BOTH", "Mathematics", "9. Some Applications of Trigonometry", "Heights, Distances & Angles of Elevation/Depression"),
        SyllabusChapter("10_m10", "Class 10", "BOTH", "Mathematics", "10. Circles", "Tangents to a Circle & Perpendicularity Theorem"),
        SyllabusChapter("10_m11", "Class 10", "Bihar Board", "Mathematics", "11. Constructions (Rachnayein)", "Line Division & Tangent Construction (BSEB)"),
        SyllabusChapter("10_m12", "Class 10", "BOTH", "Mathematics", "12. Areas Related to Circles", "Area of Sector & Segment of a Circle"),
        SyllabusChapter("10_m13", "Class 10", "BOTH", "Mathematics", "13. Surface Areas and Volumes", "Combinations of Solids: Cone, Cylinder, Sphere"),
        SyllabusChapter("10_m14", "Class 10", "BOTH", "Mathematics", "14. Statistics", "Mean (Direct/Assumed), Median & Mode of Grouped Data"),
        SyllabusChapter("10_m15", "Class 10", "BOTH", "Mathematics", "15. Probability", "Classical Definition & Complementary Events"),

        // ================= CLASS 10 SCIENCE =================
        SyllabusChapter("10_s1", "Class 10", "BOTH", "Science", "1. Chemical Reactions and Equations", "Balancing, Combination, Decomposition & Redox"),
        SyllabusChapter("10_s2", "Class 10", "BOTH", "Science", "2. Acids, Bases and Salts", "pH Scale, Baking Soda, Washing Soda & POP"),
        SyllabusChapter("10_s3", "Class 10", "BOTH", "Science", "3. Metals and Non-metals", "Reactivity Series, Ionic Bonding & Metallurgy"),
        SyllabusChapter("10_s4", "Class 10", "BOTH", "Science", "4. Carbon and its Compounds", "Covalent Bonding, Homologous Series, Ethanol & Ethanoic Acid"),
        SyllabusChapter("10_s5", "Class 10", "Bihar Board", "Science", "5. Periodic Classification of Elements", "Mendeleev & Modern Periodic Table (BSEB)"),
        SyllabusChapter("10_s6", "Class 10", "BOTH", "Science", "6. Life Processes", "Nutrition, Respiration, Transportation & Excretion"),
        SyllabusChapter("10_s7", "Class 10", "BOTH", "Science", "7. Control and Coordination", "Nervous System, Reflex Arc & Plant/Animal Hormones"),
        SyllabusChapter("10_s8", "Class 10", "BOTH", "Science", "8. How do Organisms Reproduce?", "Asexual Modes, Flower Structure & Human Reproduction"),
        SyllabusChapter("10_s9", "Class 10", "BOTH", "Science", "9. Heredity", "Mendel's Laws of Inheritance & Sex Determination"),
        SyllabusChapter("10_s10", "Class 10", "BOTH", "Science", "10. Light – Reflection and Refraction", "Mirror/Lens Formula, Magnification & Snell's Law"),
        SyllabusChapter("10_s11", "Class 10", "BOTH", "Science", "11. The Human Eye and the Colourful World", "Myopia, Hypermetropia, Prism Dispersion & Scattering"),
        SyllabusChapter("10_s12", "Class 10", "BOTH", "Science", "12. Electricity", "Ohm's Law, Series/Parallel Resistors & Joule's Heating"),
        SyllabusChapter("10_s13", "Class 10", "BOTH", "Science", "13. Magnetic Effects of Electric Current", "Right-Hand Thumb Rule, Solenoid & Domestic Circuits"),
        SyllabusChapter("10_s14", "Class 10", "BOTH", "Science", "14. Our Environment", "Ecosystem, Food Chains, 10% Law & Ozone Depletion"),

        // ================= CLASS 10 SOCIAL SCIENCE =================
        SyllabusChapter("10_h1", "Class 10", "BOTH", "Social Science (History)", "1. The Rise of Nationalism in Europe", "French Revolution, Unification of Germany & Italy"),
        SyllabusChapter("10_h2", "Class 10", "BOTH", "Social Science (History)", "2. Nationalism in India", "Non-Cooperation, Civil Disobedience & Dandi March"),
        SyllabusChapter("10_h3", "Class 10", "BOTH", "Social Science (History)", "3. The Making of a Global World", "Silk Routes, Bretton Woods & Globalization"),
        SyllabusChapter("10_h4", "Class 10", "BOTH", "Social Science (History)", "4. The Age of Industrialisation", "Proto-Industrialisation & Indian Textile Factories"),
        SyllabusChapter("10_h5", "Class 10", "BOTH", "Social Science (History)", "5. Print Culture and the Modern World", "Gutenberg Press & Print Reform in India"),
        SyllabusChapter("10_g1", "Class 10", "BOTH", "Social Science (Geography)", "1. Resources and Development", "Resource Planning, Soil Types & Conservation"),
        SyllabusChapter("10_g2", "Class 10", "BOTH", "Social Science (Geography)", "2. Forest and Wildlife Resources", "Biodiversity, Project Tiger & Community Conservation"),
        SyllabusChapter("10_g3", "Class 10", "BOTH", "Social Science (Geography)", "3. Water Resources", "Multi-Purpose River Projects & Rainwater Harvesting"),
        SyllabusChapter("10_g4", "Class 10", "BOTH", "Social Science (Geography)", "4. Agriculture", "Cropping Seasons (Rabi, Kharif, Zaid) & Major Crops"),
        SyllabusChapter("10_g5", "Class 10", "BOTH", "Social Science (Geography)", "5. Minerals and Energy Resources", "Coal, Petroleum, Non-Conventional Energy"),
        SyllabusChapter("10_g6", "Class 10", "BOTH", "Social Science (Geography)", "6. Manufacturing Industries", "Agro & Mineral Based Industries, Pollution Control"),
        SyllabusChapter("10_g7", "Class 10", "BOTH", "Social Science (Geography)", "7. Lifelines of National Economy", "Roadways, Railways, Waterways & Communication"),
        SyllabusChapter("10_c1", "Class 10", "BOTH", "Social Science (Civics)", "1. Power Sharing", "Belgium & Sri Lanka Models, Forms of Power Sharing"),
        SyllabusChapter("10_c2", "Class 10", "BOTH", "Social Science (Civics)", "2. Federalism", "Three Lists, Decentralisation & Panchayati Raj"),
        SyllabusChapter("10_c3", "Class 10", "BOTH", "Social Science (Civics)", "3. Gender, Religion and Caste", "Secularism, Women's Representation & Social Divisions"),
        SyllabusChapter("10_c4", "Class 10", "BOTH", "Social Science (Civics)", "4. Political Parties", "National & State Parties, Electoral Reforms"),
        SyllabusChapter("10_c5", "Class 10", "BOTH", "Social Science (Civics)", "5. Outcomes of Democracy", "Accountability, Economic Growth & Dignity"),
        SyllabusChapter("10_e1", "Class 10", "BOTH", "Social Science (Economics)", "1. Development", "Per Capita Income, HDI & Sustainability"),
        SyllabusChapter("10_e2", "Class 10", "BOTH", "Social Science (Economics)", "2. Sectors of the Indian Economy", "Primary, Secondary, Tertiary & Organised/Unorganised"),
        SyllabusChapter("10_e3", "Class 10", "BOTH", "Social Science (Economics)", "3. Money and Credit", "Formal vs Informal Credit, SHGs & RBI"),
        SyllabusChapter("10_e4", "Class 10", "BOTH", "Social Science (Economics)", "4. Globalisation and the Indian Economy", "MNCs, WTO & Liberalisation"),

        // ================= CLASS 10 ENGLISH & HINDI =================
        SyllabusChapter("10_en1", "Class 10", "CBSE", "English", "First Flight (Prose & Poetry)", "A Letter to God, Mandela, Anne Frank, Dust of Snow"),
        SyllabusChapter("10_en2", "Class 10", "CBSE", "English", "Footprints Without Feet", "Triumph of Surgery, Thief's Story, Bholi, Necklace"),
        SyllabusChapter("10_en_b", "Class 10", "Bihar Board", "English (Panorama-2)", "Prose, Poetry & Reader (BSEB)", "The Pace for Living, Me and the Ecology Bit, Gillu"),
        SyllabusChapter("10_hi_c", "Class 10", "CBSE", "Hindi", "Kshitij-2 & Kritika-2", "Surdas, Tulsidas, Netaji ka Chashma, Mata ka Aanchal"),
        SyllabusChapter("10_hi_b", "Class 10", "Bihar Board", "Hindi (Godhuli-2)", "गद्य, काव्य एवं वर्णिका (BSEB)", "श्रम विभाजन, विष के दाँत, भारत से हम क्या सीखें, दही वाली मंगम्मा"),

        // ================= CLASS 12 PHYSICS =================
        SyllabusChapter("12_p1", "Class 12", "BOTH", "Physics", "1. Electric Charges and Fields", "Coulomb's Law, Electric Flux & Gauss's Law"),
        SyllabusChapter("12_p2", "Class 12", "BOTH", "Physics", "2. Electrostatic Potential and Capacitance", "Equipotential Surfaces, Parallel Plate Capacitor"),
        SyllabusChapter("12_p3", "Class 12", "BOTH", "Physics", "3. Current Electricity", "Drift Velocity, Kirchhoff's Rules & Wheatstone Bridge"),
        SyllabusChapter("12_p4", "Class 12", "BOTH", "Physics", "4. Moving Charges and Magnetism", "Biot-Savart Law, Ampere's Law & Moving Coil Galvanometer"),
        SyllabusChapter("12_p5", "Class 12", "BOTH", "Physics", "5. Magnetism and Matter", "Bar Magnet, Dia/Para/Ferromagnetic Materials"),
        SyllabusChapter("12_p6", "Class 12", "BOTH", "Physics", "6. Electromagnetic Induction", "Faraday's Laws, Lenz's Law, Self & Mutual Inductance"),
        SyllabusChapter("12_p7", "Class 12", "BOTH", "Physics", "7. Alternating Current", "LCR Series Circuit, Resonance, Power & Transformer"),
        SyllabusChapter("12_p8", "Class 12", "BOTH", "Physics", "8. Electromagnetic Waves", "Displacement Current & EM Spectrum Uses"),
        SyllabusChapter("12_p9", "Class 12", "BOTH", "Physics", "9. Ray Optics and Optical Instruments", "TIR, Lens Maker's Formula, Prism & Telescope"),
        SyllabusChapter("12_p10", "Class 12", "BOTH", "Physics", "10. Wave Optics", "Huygens Principle, YDSE Interference & Diffraction"),
        SyllabusChapter("12_p11", "Class 12", "BOTH", "Physics", "11. Dual Nature of Radiation and Matter", "Photoelectric Effect, Einstein's Eq & de Broglie"),
        SyllabusChapter("12_p12", "Class 12", "BOTH", "Physics", "12. Atoms", "Rutherford Model, Bohr Postulates & Hydrogen Spectrum"),
        SyllabusChapter("12_p13", "Class 12", "BOTH", "Physics", "13. Nuclei", "Mass Defect, Binding Energy, Fission & Fusion"),
        SyllabusChapter("12_p14", "Class 12", "BOTH", "Physics", "14. Semiconductor Electronics", "Intrinsic/Extrinsic, p-n Junction Diode & Rectifier"),

        // ================= CLASS 12 CHEMISTRY =================
        SyllabusChapter("12_c0", "Class 12", "Bihar Board", "Chemistry", "0. The Solid State (BSEB)", "Crystal Lattices, Packing Efficiency & Defects"),
        SyllabusChapter("12_c1", "Class 12", "BOTH", "Chemistry", "1. Solutions", "Raoult's Law, Colligative Properties & van't Hoff Factor"),
        SyllabusChapter("12_c2", "Class 12", "BOTH", "Chemistry", "2. Electrochemistry", "Nernst Equation, Kohlrausch's Law & Batteries"),
        SyllabusChapter("12_c3", "Class 12", "BOTH", "Chemistry", "3. Chemical Kinetics", "Rate Law, Integrated 0/1st Order & Arrhenius Eq"),
        SyllabusChapter("12_c3b", "Class 12", "Bihar Board", "Chemistry", "4. Surface Chemistry & p-Block (BSEB)", "Adsorption, Colloids & Group 15-18 Elements"),
        SyllabusChapter("12_c4", "Class 12", "BOTH", "Chemistry", "5. The d- and f-Block Elements", "Transition Metals, KMnO4, K2Cr2O7 & Lanthanoids"),
        SyllabusChapter("12_c5", "Class 12", "BOTH", "Chemistry", "6. Coordination Compounds", "IUPAC Naming, VBT, Crystal Field Theory & Isomerism"),
        SyllabusChapter("12_c6", "Class 12", "BOTH", "Chemistry", "7. Haloalkanes and Haloarenes", "SN1 vs SN2 Mechanisms, Optical Activity & DDT"),
        SyllabusChapter("12_c7", "Class 12", "BOTH", "Chemistry", "8. Alcohols, Phenols and Ethers", "Lucas Test, Reimer-Tiemann, Kolbe & Williamson"),
        SyllabusChapter("12_c8", "Class 12", "BOTH", "Chemistry", "9. Aldehydes, Ketones and Carboxylic Acids", "Aldol, Cannizzaro, Tollens/Fehling & HVZ Reaction"),
        SyllabusChapter("12_c9", "Class 12", "BOTH", "Chemistry", "10. Amines", "Gabriel Phthalimide, Hoffmann Bromamide & Diazonium"),
        SyllabusChapter("12_c10", "Class 12", "BOTH", "Chemistry", "11. Biomolecules", "Carbohydrates, Proteins, Enzymes, Vitamins & DNA"),

        // ================= CLASS 12 MATHEMATICS =================
        SyllabusChapter("12_m1", "Class 12", "BOTH", "Mathematics", "1. Relations and Functions", "Equivalence Relations, One-One, Onto & Composition"),
        SyllabusChapter("12_m2", "Class 12", "BOTH", "Mathematics", "2. Inverse Trigonometric Functions", "Principal Value Branch & Domain/Range Properties"),
        SyllabusChapter("12_m3", "Class 12", "BOTH", "Mathematics", "3. Matrices", "Matrix Algebra, Transpose, Symmetric & Skew-Symmetric"),
        SyllabusChapter("12_m4", "Class 12", "BOTH", "Mathematics", "4. Determinants", "Minors, Cofactors, Adjoint, Inverse & Linear Systems"),
        SyllabusChapter("12_m5", "Class 12", "BOTH", "Mathematics", "5. Continuity and Differentiability", "Chain Rule, Logarithmic & Second Order Derivatives"),
        SyllabusChapter("12_m6", "Class 12", "BOTH", "Mathematics", "6. Application of Derivatives", "Rate of Change, Increasing/Decreasing & Maxima-Minima"),
        SyllabusChapter("12_m7", "Class 12", "BOTH", "Mathematics", "7. Integrals", "Substitution, Partial Fractions, By-Parts & Definite"),
        SyllabusChapter("12_m8", "Class 12", "BOTH", "Mathematics", "8. Application of Integrals", "Area Under Simple Curves & Between Line-Parabola"),
        SyllabusChapter("12_m9", "Class 12", "BOTH", "Mathematics", "9. Differential Equations", "Order/Degree, Variable Separable, Homogeneous & Linear"),
        SyllabusChapter("12_m10", "Class 12", "BOTH", "Mathematics", "10. Vector Algebra", "Dot Product, Cross Product & Direction Cosines"),
        SyllabusChapter("12_m11", "Class 12", "BOTH", "Mathematics", "11. Three Dimensional Geometry", "Line Equations, Angle & Shortest Distance"),
        SyllabusChapter("12_m12", "Class 12", "BOTH", "Mathematics", "12. Linear Programming", "Feasible Region, Corner Points & Optimal Solution"),
        SyllabusChapter("12_m13", "Class 12", "BOTH", "Mathematics", "13. Probability", "Conditional Probability, Bayes' Theorem & Random Variable"),

        // ================= CLASS 12 BIOLOGY =================
        SyllabusChapter("12_b1", "Class 12", "BOTH", "Biology", "1. Sexual Reproduction in Flowering Plants", "Pollen, Embryo Sac, Double Fertilisation & Apomixis"),
        SyllabusChapter("12_b2", "Class 12", "BOTH", "Biology", "2. Human Reproduction", "Spermatogenesis, Oogenesis, Menstrual Cycle & Placenta"),
        SyllabusChapter("12_b3", "Class 12", "BOTH", "Biology", "3. Reproductive Health", "Contraception, MTP, STIs & ART (IVF/ZIFT)"),
        SyllabusChapter("12_b4", "Class 12", "BOTH", "Biology", "4. Principles of Inheritance and Variation", "Mendel's Crosses, Linkage & Chromosomal Disorders"),
        SyllabusChapter("12_b5", "Class 12", "BOTH", "Biology", "5. Molecular Basis of Inheritance", "DNA Replication, Transcription, Lac Operon & HGP"),
        SyllabusChapter("12_b6", "Class 12", "BOTH", "Biology", "6. Evolution", "Miller Experiment, Natural Selection & Hardy-Weinberg"),
        SyllabusChapter("12_b7", "Class 12", "BOTH", "Biology", "7. Human Health and Disease", "Immunity, Malaria, Typhoid, AIDS & Cancer"),
        SyllabusChapter("12_b8", "Class 12", "BOTH", "Biology", "8. Microbes in Human Welfare", "Bioactive Molecules, Sewage Treatment & Biofertilisers"),
        SyllabusChapter("12_b9", "Class 12", "BOTH", "Biology", "9. Biotechnology: Principles and Processes", "Restriction Enzymes, PCR, Gel Electrophoresis & Vectors"),
        SyllabusChapter("12_b10", "Class 12", "BOTH", "Biology", "10. Biotechnology and its Applications", "Bt Cotton, Gene Therapy, RNAi & GM Crops"),
        SyllabusChapter("12_b11", "Class 12", "BOTH", "Biology", "11. Organisms and Populations", "Population Growth Models & Mutualism/Predation"),
        SyllabusChapter("12_b12", "Class 12", "BOTH", "Biology", "12. Ecosystem", "Productivity, Decomposition, Energy Flow & Pyramids"),
        SyllabusChapter("12_b13", "Class 12", "BOTH", "Biology", "13. Biodiversity and Conservation", "Species-Area Relationship, Hotspots & In/Ex-situ"),

        // ================= CLASS 12 ENGLISH & HINDI =================
        SyllabusChapter("12_en_c", "Class 12", "CBSE", "English", "Flamingo & Vistas", "The Last Lesson, Deep Water, Indigo, Third Level, Tiger King"),
        SyllabusChapter("12_en_b", "Class 12", "Bihar Board", "English (Rainbow-2)", "Prose, Poetry & Story of English", "Indian Civilization & Culture, Bharat is My Home, Sweetest Love"),
        SyllabusChapter("12_hi_c", "Class 12", "CBSE", "Hindi", "Aroh-2 & Vitan-2", "Atmaparichay, Bhaktin, Silver Wedding, Joojh"),
        SyllabusChapter("12_hi_b", "Class 12", "Bihar Board", "Hindi (Digant-2)", "गद्य एवं काव्य खंड (BSEB)", "बातचीत, उसने कहा था, संपूर्ण क्रांति, कड़बक")
    )

    val formulas = listOf(
        // ================= CLASS 12 SPECIAL FORMULA VAULT =================
        FormulaItem("Coulomb's Law (Vector/Scalar)", "F = (1 / 4πε₀) · (q₁q₂ / r²)", "1/(4πε₀) = 9 × 10⁹ N·m²/C² in vacuum.", "Physics", "1. Electric Charges and Fields", "Class 12"),
        FormulaItem("Gauss's Law", "Φ = ∮ E · dA = q_enclosed / ε₀", "Total electric flux through any closed Gaussian surface.", "Physics", "1. Electric Charges and Fields", "Class 12"),
        FormulaItem("Electric Field Due to Dipole", "E_axial = 2kp/r³, E_eq = kp/r³", "For short dipole (r >> a), axial field is twice equatorial.", "Physics", "1. Electric Charges and Fields", "Class 12"),
        FormulaItem("Capacitance & Energy Stored", "C = ε₀A / d, U = ½CV² = Q²/(2C)", "With dielectric K: C' = K·C.", "Physics", "2. Electrostatic Potential and Capacitance", "Class 12"),
        FormulaItem("Drift Velocity & Current", "I = n·e·A·v_d, v_d = (eE/m)τ", "Connects microscopic drift velocity to macroscopic current.", "Physics", "3. Current Electricity", "Class 12"),
        FormulaItem("Wheatstone Bridge Balance", "P / Q = R / S", "Zero galvanometer deflection condition.", "Physics", "3. Current Electricity", "Class 12"),
        FormulaItem("Biot-Savart & Circular Loop", "B_center = μ₀I / (2R)", "Magnetic field at center of circular coil of N turns: Nμ₀I/(2R).", "Physics", "4. Moving Charges and Magnetism", "Class 12"),
        FormulaItem("Force on Moving Charge", "F = q(v × B) = qvB sinθ", "Radius of circular path r = mv/(qB).", "Physics", "4. Moving Charges and Magnetism", "Class 12"),
        FormulaItem("Faraday's Law & Motional EMF", "ε = -dΦ_B / dt, ε_rod = B·l·v", "Negative sign represents Lenz's Law opposition.", "Physics", "6. Electromagnetic Induction", "Class 12"),
        FormulaItem("LCR Impedance & Resonance", "Z = √[R² + (X_L - X_C)²], f₀ = 1/(2π√LC)", "At resonance X_L = X_C, Z = R and power factor cosφ = 1.", "Physics", "7. Alternating Current", "Class 12"),
        FormulaItem("Lens Maker's Formula", "1/f = (n₂/n₁ - 1)(1/R₁ - 1/R₂)", "Crucial for 5-mark board ray optics derivations.", "Physics", "9. Ray Optics and Optical Instruments", "Class 12"),
        FormulaItem("Prism Minimum Deviation", "n = sin[(A + δ_m)/2] / sin(A/2)", "Refractive index of prism material.", "Physics", "9. Ray Optics and Optical Instruments", "Class 12"),
        FormulaItem("YDSE Fringe Width", "β = λD / d", "Distance between two consecutive bright or dark fringes.", "Physics", "10. Wave Optics", "Class 12"),
        FormulaItem("Einstein's Photoelectric Eq", "K_max = hν - φ₀ = eV₀", "φ₀ = hν₀ is the work function of the metal.", "Physics", "11. Dual Nature of Radiation and Matter", "Class 12"),
        FormulaItem("de Broglie Wavelength", "λ = h / p = h / √(2m·qV)", "For electron accelerated through V volts: λ ≈ 12.27 / √V Å.", "Physics", "11. Dual Nature of Radiation and Matter", "Class 12"),
        FormulaItem("Bohr Radius & Energy", "r_n = 0.529(n²/Z) Å, E_n = -13.6(Z²/n²) eV", "Ground state Hydrogen energy = -13.6 eV.", "Physics", "12. Atoms", "Class 12"),

        // Chemistry Class 12
        FormulaItem("Raoult's Law & Colligative", "ΔT_b = i·K_b·m, π = i·C·R·T", "i = van't Hoff factor for association/dissociation.", "Chemistry", "1. Solutions", "Class 12"),
        FormulaItem("Nernst Equation (298 K)", "E_cell = E°_cell - (0.0591 / n) log Q", "At equilibrium E_cell = 0 and ΔG° = -nFE°_cell.", "Chemistry", "2. Electrochemistry", "Class 12"),
        FormulaItem("Kohlrausch's Law", "Λ°_m(AxBy) = x·λ°(A⁺) + y·λ°(B⁻)", "Used to find degree of dissociation α = Λ_m / Λ°_m.", "Chemistry", "2. Electrochemistry", "Class 12"),
        FormulaItem("First Order Rate & Half-Life", "k = (2.303/t) log([R]₀/[R]), t₁/₂ = 0.693/k", "Half-life of 1st order reaction is independent of [R]₀.", "Chemistry", "3. Chemical Kinetics", "Class 12"),
        FormulaItem("Arrhenius Equation", "k = A·e^(-E_a / RT)", "log(k₂/k₁) = (E_a / 2.303R)[1/T₁ - 1/T₂].", "Chemistry", "3. Chemical Kinetics", "Class 12"),

        // Maths Class 12
        FormulaItem("Inverse Trig Identities", "sin⁻¹x + cos⁻¹x = π/2, tan⁻¹x + tan⁻¹y = tan⁻¹((x+y)/(1-xy))", "Valid for xy < 1 and x,y ∈ [-1,1].", "Mathematics", "2. Inverse Trigonometric Functions", "Class 12"),
        FormulaItem("Matrix Adjoint & Inverse", "A⁻¹ = adj(A) / |A|, A·adj(A) = |A|I", "Matrix is invertible iff |A| ≠ 0 (non-singular).", "Mathematics", "4. Determinants", "Class 12"),
        FormulaItem("Standard Integrals", "∫ dx/(x²-a²) = (1/2a)ln|(x-a)/(x+a)|", "∫ eˣ[f(x)+f'(x)]dx = eˣf(x) + C.", "Mathematics", "7. Integrals", "Class 12"),
        FormulaItem("Linear Differential Equation", "dy/dx + Py = Q ⇒ y·IF = ∫ Q·IF dx + C", "Integrating Factor IF = e^(∫ P dx).", "Mathematics", "9. Differential Equations", "Class 12"),
        FormulaItem("Shortest Distance (Skew Lines)", "d = |(a₂ - a₁)·(b₁ × b₂)| / |b₁ × b₂|", "Lines are coplanar if numerator is 0.", "Mathematics", "11. Three Dimensional Geometry", "Class 12"),
        FormulaItem("Bayes' Theorem", "P(Eᵢ|A) = P(Eᵢ)P(A|Eᵢ) / Σ P(Eⱼ)P(A|Eⱼ)", "Posterior probability given event A occurred.", "Mathematics", "13. Probability", "Class 12"),

        // ================= CLASS 10 FORMULAS =================
        FormulaItem("Quadratic Formula & Roots", "x = [-b ± √(b² - 4ac)] / 2a", "D = b² - 4ac > 0 (real distinct), D = 0 (equal).", "Mathematics", "4. Quadratic Equations", "Class 10"),
        FormulaItem("AP nth Term & Sum", "a_n = a + (n-1)d, S_n = (n/2)[2a + (n-1)d]", "Sum using last term l: S_n = (n/2)(a + l).", "Mathematics", "5. Arithmetic Progressions", "Class 10"),
        FormulaItem("Distance & Section Formula", "d = √[(x₂-x₁)² + (y₂-y₁)²]", "Section: ((m₁x₂+m₂x₁)/(m₁+m₂), (m₁y₂+m₂y₁)/(m₁+m₂)).", "Mathematics", "7. Coordinate Geometry", "Class 10"),
        FormulaItem("Trigonometric Identities", "sin²θ + cos²θ = 1, 1 + tan²θ = sec²θ, 1 + cot²θ = cosec²θ", "sin(90°-θ) = cosθ.", "Mathematics", "8. Introduction to Trigonometry", "Class 10"),
        FormulaItem("Mirror & Lens Formula", "1/f = 1/v + 1/u (Mirror), 1/f = 1/v - 1/u (Lens)", "Power P = 1/f(m) in Dioptres (D).", "Science", "10. Light – Reflection and Refraction", "Class 10"),
        FormulaItem("Ohm's Law & Power", "V = IR, P = VI = I²R = V²/R, H = I²Rt", "1 kWh = 3.6 × 10⁶ Joules.", "Science", "12. Electricity", "Class 10")
    )

    fun chaptersFor(className: String, board: String): List<SyllabusChapter> {
        return chapters.filter { it.className == className && (it.board == "BOTH" || it.board == board) }
    }

    val quizzes = listOf(
        // ================= CLASS 12 MATHEMATICS QUIZ =================
        QuizItem("If A is a 3x3 matrix and |A| = 5, then |adj(A)| equals:", listOf("5", "25", "125", "1/5"), 1, "Class 12", "Maths: Determinants"),
        QuizItem("The principal value of sin⁻¹(-1/2) is:", listOf("π/6", "-π/6", "π/3", "-π/3"), 1, "Class 12", "Maths: Inverse Trig"),
        QuizItem("Derivative of e^(sin x) with respect to x is:", listOf("cos x · e^(sin x)", "sin x · e^(cos x)", "e^(sin x)", "-cos x · e^(sin x)"), 0, "Class 12", "Maths: Continuity & Diff"),
        QuizItem("∫ dx / (1 + x²) equals:", listOf("sin⁻¹x + C", "tan⁻¹x + C", "sec⁻¹x + C", "log|1+x²| + C"), 1, "Class 12", "Maths: Integrals"),
        QuizItem("The order and degree of (d²y/dx²)³ + (dy/dx)² + y = 0 are:", listOf("Order 2, Degree 3", "Order 3, Degree 2", "Order 2, Degree 2", "Order 1, Degree 3"), 0, "Class 12", "Maths: Differential Eq"),
        QuizItem("If |a × b| = |a · b|, the angle between vectors a and b is:", listOf("0°", "30°", "45°", "90°"), 2, "Class 12", "Maths: Vector Algebra"),
        QuizItem("If P(A) = 0.4, P(B) = 0.5 and A, B are independent, then P(A ∩ B) is:", listOf("0.9", "0.2", "0.1", "0.25"), 1, "Class 12", "Maths: Probability"),

        // ================= CLASS 12 PHYSICS & CHEMISTRY QUIZ =================
        QuizItem("SI unit of Electric Flux is:", listOf("N·m²/C", "N/C", "C/m²", "V/m"), 0, "Class 12", "Physics: Electrostatics"),
        QuizItem("In an LCR series circuit at resonance, power factor cosφ is:", listOf("0", "0.5", "1", "∞"), 2, "Class 12", "Physics: Alternating Current"),
        QuizItem("Which unit has NO effect of temperature on concentration?", listOf("Molarity", "Normality", "Molality", "Formality"), 2, "Class 12", "Chemistry: Solutions"),
        QuizItem("Unit of rate constant k for a First Order reaction is:", listOf("mol L⁻¹ s⁻¹", "s⁻¹", "L mol⁻¹ s⁻¹", "L² mol⁻² s⁻¹"), 1, "Class 12", "Chemistry: Kinetics"),

        // ================= CLASS 10 MATHEMATICS QUIZ =================
        QuizItem("HCF(96, 404) × LCM(96, 404) equals:", listOf("96 × 404", "96 + 404", "404 / 96", "4"), 0, "Class 10", "Maths: Real Numbers"),
        QuizItem("If discriminant D = b² - 4ac = 0, the quadratic equation has:", listOf("No real roots", "Two distinct real roots", "Two equal real roots", "Infinite roots"), 2, "Class 10", "Maths: Quadratic Eq"),
        QuizItem("10th term of the AP: 2, 7, 12, ... is:", listOf("45", "47", "49", "52"), 1, "Class 10", "Maths: Arithmetic Prog"),
        QuizItem("Distance of point P(3, 4) from the origin (0, 0) is:", listOf("3", "4", "5", "7"), 2, "Class 10", "Maths: Coordinate Geo"),
        QuizItem("Value of 9 sec²A - 9 tan²A is:", listOf("1", "9", "8", "0"), 1, "Class 10", "Maths: Trigonometry"),
        QuizItem("Probability of a sure (certain) event is always:", listOf("0", "0.5", "1", "-1"), 2, "Class 10", "Maths: Probability"),

        // ================= CLASS 10 SCIENCE QUIZ =================
        QuizItem("pH of pure neutral water at 25°C is:", listOf("0", "5", "7", "14"), 2, "Class 10", "Science: Acids & Bases"),
        QuizItem("SI unit of Power of a Lens is:", listOf("Watt", "Dioptre", "Joule", "Tesla"), 1, "Class 10", "Science: Light")
    )

    fun formulasFor(className: String): List<FormulaItem> {
        return formulas.filter { it.className == className }
    }
}
