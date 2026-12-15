package com.ka17aan.youstudy.data

data class SyllabusChapter(
    val id: String,
    val className: String,
    val board: String, // "CBSE", "Bihar Board", or "BOTH"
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

object SyllabusCatalog {

    val chapters = listOf(
        // ================= CLASS 10 =================
        SyllabusChapter("10_m1", "Class 10", "BOTH", "Maths", "Real Numbers", "Euclid / Fundamental Theorem of Arithmetic"),
        SyllabusChapter("10_m2", "Class 10", "BOTH", "Maths", "Polynomials", "Zeroes & Coefficient Relations"),
        SyllabusChapter("10_m3", "Class 10", "BOTH", "Maths", "Quadratic Equations", "Roots & Discriminant (D = b² - 4ac)"),
        SyllabusChapter("10_m4", "Class 10", "BOTH", "Maths", "Arithmetic Progressions", "nth Term & Sum of n Terms"),
        SyllabusChapter("10_m5", "Class 10", "BOTH", "Maths", "Triangles", "BPT (Thales) & Similarity Criteria"),
        SyllabusChapter("10_m6", "Class 10", "BOTH", "Maths", "Trigonometry", "Identities, Heights & Distances"),
        SyllabusChapter("10_m7", "Class 10", "BOTH", "Maths", "Statistics & Probability", "Mean, Median, Mode & Events"),
        SyllabusChapter("10_s1", "Class 10", "BOTH", "Science", "Chemical Reactions & Equations", "Balancing & Types of Reactions"),
        SyllabusChapter("10_s2", "Class 10", "BOTH", "Science", "Acids, Bases and Salts", "pH Scale, Bleaching Powder, Baking Soda"),
        SyllabusChapter("10_s3", "Class 10", "BOTH", "Science", "Metals and Non-Metals", "Reactivity Series & Extraction"),
        SyllabusChapter("10_s4", "Class 10", "BOTH", "Science", "Carbon and its Compounds", "IUPAC, Homologous Series, Ethanol"),
        SyllabusChapter("10_s5", "Class 10", "BOTH", "Science", "Life Processes", "Nutrition, Respiration, Circulation"),
        SyllabusChapter("10_s6", "Class 10", "BOTH", "Science", "Light: Reflection & Refraction", "Mirror & Lens Formula, Power"),
        SyllabusChapter("10_s7", "Class 10", "BOTH", "Science", "Electricity", "Ohm's Law, Resistance, Power & Heat"),
        SyllabusChapter("10_s8", "Class 10", "BOTH", "Science", "Magnetic Effects of Current", "Fleming's Rules & Domestic Circuits"),
        SyllabusChapter("10_b1", "Class 10", "Bihar Board", "Hindi / Godhuli", "गद्य एवं पद्य खंड (BSEB)", "Shram Vibhajan, Vish ke Dant, Kabir/Guru Nanak"),

        // ================= CLASS 11 =================
        SyllabusChapter("11_p1", "Class 11", "BOTH", "Physics", "Units and Measurements", "Dimensional Analysis & Significant Figures"),
        SyllabusChapter("11_p2", "Class 11", "BOTH", "Physics", "Motion in a Straight Line & Plane", "Kinematic Equations & Projectile Motion"),
        SyllabusChapter("11_p3", "Class 11", "BOTH", "Physics", "Laws of Motion", "Newton's Laws, Friction & Circular Motion"),
        SyllabusChapter("11_p4", "Class 11", "BOTH", "Physics", "Work, Energy and Power", "Work-Energy Theorem & Collisions"),
        SyllabusChapter("11_p5", "Class 11", "BOTH", "Physics", "Rotational Motion", "Moment of Inertia, Torque & Angular Momentum"),
        SyllabusChapter("11_p6", "Class 11", "BOTH", "Physics", "Gravitation", "Kepler's Laws, Escape Velocity & g Variation"),
        SyllabusChapter("11_p7", "Class 11", "BOTH", "Physics", "Thermodynamics & KTG", "1st/2nd Law, Carnot Engine, RMS Speed"),
        SyllabusChapter("11_c1", "Class 11", "BOTH", "Chemistry", "Some Basic Concepts", "Mole Concept, Molarity & Stoichiometry"),
        SyllabusChapter("11_c2", "Class 11", "BOTH", "Chemistry", "Structure of Atom", "Bohr Model, Quantum Numbers, Orbitals"),
        SyllabusChapter("11_c3", "Class 11", "BOTH", "Chemistry", "Chemical Bonding", "VSEPR, Hybridization & MOT"),
        SyllabusChapter("11_c4", "Class 11", "BOTH", "Chemistry", "Equilibrium", "Kc, Kp, Le Chatelier & pH Buffer"),
        SyllabusChapter("11_c5", "Class 11", "BOTH", "Chemistry", "Organic Chemistry Basics", "IUPAC, Inductive, Resonance & Hyperconjugation"),
        SyllabusChapter("11_m1", "Class 11", "BOTH", "Maths", "Sets, Relations & Functions", "Domain, Range & Types of Functions"),
        SyllabusChapter("11_m2", "Class 11", "BOTH", "Maths", "Trigonometric Functions", "Compound Angles & General Solutions"),
        SyllabusChapter("11_m3", "Class 11", "BOTH", "Maths", "Complex Numbers & Quadratic", "Argand Plane, Modulus & Conjugate"),
        SyllabusChapter("11_m4", "Class 11", "BOTH", "Maths", "Conic Sections & Straight Lines", "Circle, Parabola, Ellipse, Hyperbola"),
        SyllabusChapter("11_m5", "Class 11", "BOTH", "Maths", "Limits and Derivatives", "Standard Limits & First Principle"),

        // ================= CLASS 12 =================
        SyllabusChapter("12_p1", "Class 12", "BOTH", "Physics", "Electric Charges & Capacitance", "Coulomb's Law, Gauss Law, Capacitors"),
        SyllabusChapter("12_p2", "Class 12", "BOTH", "Physics", "Current Electricity", "Kirchhoff's Laws, Wheatstone Bridge, Drift Velocity"),
        SyllabusChapter("12_p3", "Class 12", "BOTH", "Physics", "Moving Charges & Magnetism", "Biot-Savart, Ampere Law, Galvanometer"),
        SyllabusChapter("12_p4", "Class 12", "BOTH", "Physics", "EMI & Alternating Current", "Faraday Law, Lenz Law, LCR Resonance, Transformer"),
        SyllabusChapter("12_p5", "Class 12", "BOTH", "Physics", "Ray & Wave Optics", "Lens Maker, Prism, YDSE Interference"),
        SyllabusChapter("12_p6", "Class 12", "BOTH", "Physics", "Modern Physics & Semiconductors", "Photoelectric, Bohr, p-n Junction, Logic Gates"),
        SyllabusChapter("12_c1", "Class 12", "BOTH", "Chemistry", "Solutions", "Raoult's Law, Colligative Properties, Van't Hoff"),
        SyllabusChapter("12_c2", "Class 12", "BOTH", "Chemistry", "Electrochemistry", "Nernst Equation, Kohlrausch Law, Batteries"),
        SyllabusChapter("12_c3", "Class 12", "BOTH", "Chemistry", "Chemical Kinetics", "Order of Reaction, Half-Life, Arrhenius Eq"),
        SyllabusChapter("12_c4", "Class 12", "BOTH", "Chemistry", "d & f Block + Coordination", "Lanthanoid Contraction, CFT, IUPAC"),
        SyllabusChapter("12_c5", "Class 12", "BOTH", "Chemistry", "Aldehydes, Ketones & Amines", "Aldol, Cannizzaro, Gabriel Phthalimide"),
        SyllabusChapter("12_m1", "Class 12", "BOTH", "Maths", "Matrices & Determinants", "Inverse, Adjoint & System of Equations"),
        SyllabusChapter("12_m2", "Class 12", "BOTH", "Maths", "Continuity & Differentiation", "Chain Rule, Maxima-Minima, Rate of Change"),
        SyllabusChapter("12_m3", "Class 12", "BOTH", "Maths", "Integrals & Differential Eq", "Definite Integrals, Area, Linear DE"),
        SyllabusChapter("12_m4", "Class 12", "BOTH", "Maths", "Vectors & 3D Geometry", "Dot/Cross Product, Shortest Distance"),
        SyllabusChapter("12_m5", "Class 12", "BOTH", "Maths", "Probability", "Bayes Theorem & Random Variables"),
        SyllabusChapter("12_b1", "Class 12", "Bihar Board", "Hindi / Digant-2", "दिगंत भाग-2 (BSEB)", "Baatcheet, Usne Kaha Tha, Sampurna Kranti")
    )

    val formulas = listOf(
        // Class 10
        FormulaItem("Quadratic Formula", "x = [-b ± √(b² - 4ac)] / 2a", "D = b² - 4ac > 0 (Real & Distinct roots)", "Maths", "Quadratic Equations", "Class 10"),
        FormulaItem("AP nth Term & Sum", "an = a + (n-1)d  |  Sn = (n/2)[2a + (n-1)d]", "a = First term, d = Common difference", "Maths", "Arithmetic Progressions", "Class 10"),
        FormulaItem("Trigonometric Identities", "sin²θ + cos²θ = 1  |  1 + tan²θ = sec²θ", "Fundamental identities for proving questions", "Maths", "Trigonometry", "Class 10"),
        FormulaItem("Mirror & Lens Formula", "1/f = 1/v + 1/u (Mirror)  |  1/f = 1/v - 1/u (Lens)", "Sign convention ke saath u, v, f rakhein", "Science", "Light: Reflection & Refraction", "Class 10"),
        FormulaItem("Ohm's Law & Joule Heating", "V = I·R  |  H = I²·R·t  |  P = V·I", "R = ρ(L/A), Power unit = Watt", "Science", "Electricity", "Class 10"),

        // Class 11
        FormulaItem("Kinematic Equations", "v = u + at  |  s = ut + ½at²  |  v² = u² + 2as", "Valid for constant acceleration (a)", "Physics", "Motion in a Straight Line & Plane", "Class 11"),
        FormulaItem("Projectile Range & Max Height", "H = u²sin²θ / 2g  |  R = u²sin2θ / g", "Max range at θ = 45°", "Physics", "Motion in a Straight Line & Plane", "Class 11"),
        FormulaItem("Escape Velocity", "ve = √(2GM / R) = √(2gR)", "Earth ke liye ~ 11.2 km/s", "Physics", "Gravitation", "Class 11"),
        FormulaItem("Ideal Gas & First Law", "PV = nRT  |  ΔQ = ΔU + ΔW", "R = 8.314 J/mol·K", "Physics", "Thermodynamics & KTG", "Class 11"),
        FormulaItem("Molarity & Molality", "M = n / V(L)  |  m = n / W_solvent(kg)", "Molality temperature-independent hoti hai", "Chemistry", "Some Basic Concepts", "Class 11"),
        FormulaItem("Slope & Distance of Line", "y - y₁ = m(x - x₁)  |  d = |Ax₁ + By₁ + C| / √(A²+B²)", "m = tanθ = (y₂ - y₁)/(x₂ - x₁)", "Maths", "Conic Sections & Straight Lines", "Class 11"),

        // Class 12
        FormulaItem("Coulomb's Law & Gauss Law", "F = k·q₁q₂ / r²  |  Φ = ∮E·dA = q_in / ε₀", "k = 9 × 10⁹ N·m²/C²", "Physics", "Electric Charges & Capacitance", "Class 12"),
        FormulaItem("Drift Velocity & Current", "I = n·e·A·vd  |  vd = (eE / m)τ", "τ = Relaxation time", "Physics", "Current Electricity", "Class 12"),
        FormulaItem("LCR Resonance Frequency", "f₀ = 1 / [2π√(LC)]  |  Z = √[R² + (XL - XC)²]", "At resonance XL = XC, Z = R (min)", "Physics", "EMI & Alternating Current", "Class 12"),
        FormulaItem("Lens Maker & YDSE Fringe", "1/f = (μ - 1)(1/R₁ - 1/R₂)  |  β = λD / d", "β = Fringe width in YDSE", "Physics", "Ray & Wave Optics", "Class 12"),
        FormulaItem("Einstein Photoelectric Eq", "hν = φ₀ + K_max = hν₀ + eV₀", "V₀ = Stopping potential", "Physics", "Modern Physics & Semiconductors", "Class 12"),
        FormulaItem("Nernst Equation (298K)", "E_cell = E°_cell - (0.0591 / n) log Q", "Q = [Products] / [Reactants]", "Chemistry", "Electrochemistry", "Class 12"),
        FormulaItem("First Order Kinetics", "k = (2.303 / t) log(a / (a - x))  |  t₁/₂ = 0.693 / k", "Half-life initial concentration se independent hai", "Chemistry", "Chemical Kinetics", "Class 12"),
        FormulaItem("Integration by Parts", "∫u·v dx = u∫v dx - ∫(u' ∫v dx) dx", "ILATE rule se u choose karein", "Maths", "Integrals & Differential Eq", "Class 12"),
        FormulaItem("Bayes' Theorem", "P(Ei|A) = [P(Ei)·P(A|Ei)] / Σ[P(Ej)·P(A|Ej)]", "Conditional probability ke liye", "Maths", "Probability", "Class 12")
    )

    val quizzes = listOf(
        // Class 10
        StudyQuestion("Class 10: Ohm's Law ke according agar Resistance double aur Voltage constant ho, toh Current kitna hoga?", listOf("Double", "Half (Aadha)", "4 times", "Same"), 1, "Electricity", "Class 10"),
        StudyQuestion("Class 10: Pure water ka pH value kya hota hai?", listOf("0", "5", "7", "14"), 2, "Acids, Bases and Salts", "Class 10"),
        StudyQuestion("Class 10: Quadratic equation ax² + bx + c = 0 me real & equal roots kab hote hain?", listOf("D > 0", "D = 0", "D < 0", "a = 0"), 1, "Quadratic Equations", "Class 10"),
        StudyQuestion("Class 10: Convex lens ka focal length sign convention me kaisa hota hai?", listOf("Negative", "Positive", "Zero", "Infinite"), 1, "Light: Reflection & Refraction", "Class 10"),

        // Class 11
        StudyQuestion("Class 11: Projectile motion me maximum horizontal range kis angle par milti hai?", listOf("30°", "45°", "60°", "90°"), 1, "Motion in a Straight Line & Plane", "Class 11"),
        StudyQuestion("Class 11: Kaunsi concentration term temperature change hone par bhi nahi badalti?", listOf("Molarity", "Normality", "Molality", "Volume %"), 2, "Some Basic Concepts", "Class 11"),
        StudyQuestion("Class 11: Earth ki surface se Escape Velocity lagbhag kitni hoti hai?", listOf("7.9 km/s", "9.8 km/s", "11.2 km/s", "330 m/s"), 2, "Gravitation", "Class 11"),
        StudyQuestion("Class 11: lim (x -> 0) (sin x / x) ki value kya hoti hai?", listOf("0", "1", "∞", "-1"), 1, "Limits and Derivatives", "Class 11"),

        // Class 12
        StudyQuestion("Class 12: Electric Flux (Φ) ki SI unit kya hai?", listOf("N/C", "N·m²/C", "J/C", "A·m"), 1, "Electric Charges & Capacitance", "Class 12"),
        StudyQuestion("Class 12: First-order reaction ka half-life (t₁/₂) kis par depend karta hai?", listOf("Initial concentration", "Sirf Rate constant (k)", "Pressure", "Volume"), 1, "Chemical Kinetics", "Class 12"),
        StudyQuestion("Class 12: Series LCR circuit me resonance par Impedance (Z) kitna hota hai?", listOf("XL + XC", "Zero", "Minimum (Z = R)", "Infinite"), 2, "EMI & Alternating Current", "Class 12"),
        StudyQuestion("Class 12: ∫ (1/x) dx ki value kya hoti hai?", listOf("x²/2 + C", "log|x| + C", "-1/x² + C", "e^x + C"), 1, "Integrals & Differential Eq", "Class 12")
    )
}
