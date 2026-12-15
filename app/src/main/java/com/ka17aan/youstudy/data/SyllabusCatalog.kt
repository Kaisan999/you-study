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

object SyllabusCatalog {

    val chapters = listOf(
        // ================= CLASS 9 =================
        SyllabusChapter("9_m1", "Class 9", "BOTH", "Mathematics", "1. Number Systems", "Rational, Irrational & Real Exponents"),
        SyllabusChapter("9_m2", "Class 9", "BOTH", "Mathematics", "2. Polynomials", "Remainder, Factor Theorem & Identities"),
        SyllabusChapter("9_m3", "Class 9", "BOTH", "Mathematics", "3. Coordinate Geometry & Linear Eq", "Cartesian Plane & Two Variables"),
        SyllabusChapter("9_m4", "Class 9", "BOTH", "Mathematics", "4. Lines, Angles & Triangles", "Congruence Rules (SAS, ASA, SSS)"),
        SyllabusChapter("9_m5", "Class 9", "BOTH", "Mathematics", "5. Quadrilaterals & Circles", "Mid-Point Theorem & Cyclic Quadrilaterals"),
        SyllabusChapter("9_m6", "Class 9", "BOTH", "Mathematics", "6. Heron's Formula & Surface Areas", "Cone, Sphere & Hemisphere"),
        SyllabusChapter("9_m7", "Class 9", "BOTH", "Mathematics", "7. Statistics", "Bar Graphs, Histograms & Frequency Polygons"),
        SyllabusChapter("9_s1", "Class 9", "BOTH", "Science", "1. Matter in Our Surroundings", "States of Matter & Evaporation"),
        SyllabusChapter("9_s2", "Class 9", "BOTH", "Science", "2. Atoms, Molecules & Structure", "Mole Concept, Valency & Bohr Model"),
        SyllabusChapter("9_s3", "Class 9", "BOTH", "Science", "3. Cell & Tissues", "Plant vs Animal Cell, Meristematic Tissues"),
        SyllabusChapter("9_s4", "Class 9", "BOTH", "Science", "4. Motion & Force-Laws of Motion", "Equations of Motion & Momentum"),
        SyllabusChapter("9_s5", "Class 9", "BOTH", "Science", "5. Gravitation, Work & Sound", "Archimedes Principle, Energy & Echo"),

        // ================= CLASS 10 =================
        SyllabusChapter("10_m1", "Class 10", "BOTH", "Mathematics", "1. Real Numbers", "Fundamental Theorem of Arithmetic"),
        SyllabusChapter("10_m2", "Class 10", "BOTH", "Mathematics", "2. Polynomials & Linear Equations", "Zeroes, Substitution & Elimination"),
        SyllabusChapter("10_m3", "Class 10", "BOTH", "Mathematics", "3. Quadratic Equations", "Quadratic Formula & Discriminant"),
        SyllabusChapter("10_m4", "Class 10", "BOTH", "Mathematics", "4. Arithmetic Progressions", "nth Term & Sum of n Terms"),
        SyllabusChapter("10_m5", "Class 10", "BOTH", "Mathematics", "5. Triangles & Coordinate Geometry", "BPT, Similarity, Distance & Section"),
        SyllabusChapter("10_m6", "Class 10", "BOTH", "Mathematics", "6. Trigonometry & Applications", "Identities, Heights & Distances"),
        SyllabusChapter("10_m7", "Class 10", "BOTH", "Mathematics", "7. Circles & Mensuration", "Tangents, Sector Area & Solid Combinations"),
        SyllabusChapter("10_m8", "Class 10", "BOTH", "Mathematics", "8. Statistics & Probability", "Mean, Median, Mode & Events"),
        SyllabusChapter("10_s1", "Class 10", "BOTH", "Science", "1. Chemical Reactions & Equations", "Balancing & Types of Reactions"),
        SyllabusChapter("10_s2", "Class 10", "BOTH", "Science", "2. Acids, Bases and Salts", "pH Scale, Bleaching Powder, POP"),
        SyllabusChapter("10_s3", "Class 10", "BOTH", "Science", "3. Metals, Non-Metals & Carbon", "Reactivity, IUPAC & Ethanol"),
        SyllabusChapter("10_s4", "Class 10", "BOTH", "Science", "4. Life Processes & Control", "Nutrition, Respiration & Hormones"),
        SyllabusChapter("10_s5", "Class 10", "BOTH", "Science", "5. Reproduction & Heredity", "Mendel's Laws & Sex Determination"),
        SyllabusChapter("10_s6", "Class 10", "BOTH", "Science", "6. Light & Human Eye", "Mirror/Lens Formula, Prism & Defects"),
        SyllabusChapter("10_s7", "Class 10", "BOTH", "Science", "7. Electricity & Magnetic Effects", "Ohm's Law, Power & Fleming's Rules"),
        SyllabusChapter("10_bh1", "Class 10", "Bihar Board", "Hindi (Godhuli-2)", "गद्य एवं काव्य खंड (BSEB)", "श्रम विभाजन, विष के दाँत, गुरु नानक"),

        // ================= CLASS 11 =================
        SyllabusChapter("11_p1", "Class 11", "BOTH", "Physics", "1. Units, Motion in 1D & 2D", "Dimensions, Projectile & Circular Motion"),
        SyllabusChapter("11_p2", "Class 11", "BOTH", "Physics", "2. Laws of Motion & Work-Energy", "Friction, Collisions & Power"),
        SyllabusChapter("11_p3", "Class 11", "BOTH", "Physics", "3. Rotational Motion & Gravitation", "Moment of Inertia, Torque & Escape Velocity"),
        SyllabusChapter("11_p4", "Class 11", "BOTH", "Physics", "4. Solids, Fluids & Thermal", "Bernoulli, Viscosity & Calorimetry"),
        SyllabusChapter("11_p5", "Class 11", "BOTH", "Physics", "5. Thermodynamics, KTG & Waves", "Carnot, SHM & Standing Waves"),
        SyllabusChapter("11_c1", "Class 11", "BOTH", "Chemistry", "1. Mole Concept & Atomic Structure", "Quantum Numbers & Stoichiometry"),
        SyllabusChapter("11_c2", "Class 11", "BOTH", "Chemistry", "2. Periodicity & Chemical Bonding", "VSEPR, Hybridization & MOT"),
        SyllabusChapter("11_c3", "Class 11", "BOTH", "Chemistry", "3. Thermodynamics & Equilibrium", "Enthalpy, Kc/Kp & Buffer"),
        SyllabusChapter("11_c4", "Class 11", "BOTH", "Chemistry", "4. Organic Basics & Hydrocarbons", "IUPAC, Resonance, Alkane/Alkene/Benzene"),
        SyllabusChapter("11_m1", "Class 11", "BOTH", "Mathematics", "1. Sets, Relations & Trigonometry", "Domain/Range & Compound Angles"),
        SyllabusChapter("11_m2", "Class 11", "BOTH", "Mathematics", "2. Complex Numbers, P&C & Binomial", "Argand Plane, nCr & Series"),
        SyllabusChapter("11_m3", "Class 11", "BOTH", "Mathematics", "3. Straight Lines, Conics & Calculus", "Parabola, Ellipse, Limits & Derivatives"),

        // ================= CLASS 12 =================
        SyllabusChapter("12_p1", "Class 12", "BOTH", "Physics", "1. Electric Charges and Fields", "Coulomb's Law, Electric Field & Gauss Law"),
        SyllabusChapter("12_p2", "Class 12", "BOTH", "Physics", "2. Electrostatic Potential & Capacitance", "Equipotential, Capacitors & Energy"),
        SyllabusChapter("12_p3", "Class 12", "BOTH", "Physics", "3. Current Electricity", "Drift Velocity, Kirchhoff & Wheatstone"),
        SyllabusChapter("12_p4", "Class 12", "BOTH", "Physics", "4. Moving Charges & Magnetism", "Biot-Savart, Ampere Law & Galvanometer"),
        SyllabusChapter("12_p5", "Class 12", "BOTH", "Physics", "5. EMI & Alternating Current", "Faraday Law, LCR Resonance & Transformer"),
        SyllabusChapter("12_p6", "Class 12", "BOTH", "Physics", "6. Ray & Wave Optics", "Lens Maker, Prism, YDSE & Diffraction"),
        SyllabusChapter("12_p7", "Class 12", "BOTH", "Physics", "7. Dual Nature, Atoms & Nuclei", "Photoelectric, Bohr & Binding Energy"),
        SyllabusChapter("12_p8", "Class 12", "BOTH", "Physics", "8. Semiconductor Electronics", "p-n Junction, Rectifier & Logic Gates"),

        SyllabusChapter("12_c1", "Class 12", "BOTH", "Chemistry", "1. Solutions", "Raoult's Law & Colligative Properties"),
        SyllabusChapter("12_c2", "Class 12", "BOTH", "Chemistry", "2. Electrochemistry", "Nernst Equation, Kohlrausch & Cells"),
        SyllabusChapter("12_c3", "Class 12", "BOTH", "Chemistry", "3. Chemical Kinetics", "Order, Half-Life & Arrhenius Eq"),
        SyllabusChapter("12_c4", "Class 12", "BOTH", "Chemistry", "4. d & f-Block + Coordination", "Lanthanoid Contraction, IUPAC & CFT"),
        SyllabusChapter("12_c5", "Class 12", "BOTH", "Chemistry", "5. Haloalkanes, Alcohols & Phenols", "SN1/SN2, Lucas & Reimer-Tiemann"),
        SyllabusChapter("12_c6", "Class 12", "BOTH", "Chemistry", "6. Aldehydes, Ketones & Amines", "Aldol, Cannizzaro, Gabriel & Diazonium"),
        SyllabusChapter("12_c7", "Class 12", "BOTH", "Chemistry", "7. Biomolecules", "Carbohydrates, Proteins & DNA/RNA"),

        SyllabusChapter("12_m1", "Class 12", "BOTH", "Mathematics", "1. Relations, Functions & Inverse Trig", "Bijective & Principal Values"),
        SyllabusChapter("12_m2", "Class 12", "BOTH", "Mathematics", "2. Matrices & Determinants", "Adjoint, Inverse & Cramer/Matrix Method"),
        SyllabusChapter("12_m3", "Class 12", "BOTH", "Mathematics", "3. Continuity, Differentiation & AOD", "Chain Rule, Maxima-Minima"),
        SyllabusChapter("12_m4", "Class 12", "BOTH", "Mathematics", "4. Integrals & Differential Equations", "Definite Properties, Area & Linear DE"),
        SyllabusChapter("12_m5", "Class 12", "BOTH", "Mathematics", "5. Vectors, 3D & Probability", "Shortest Distance, Bayes Theorem"),
        SyllabusChapter("12_bh1", "Class 12", "Bihar Board", "Hindi (Digant-2)", "दिगंत भाग-2 (BSEB)", "बातचीत, उसने कहा था, संपूर्ण क्रांति")
    )

    val formulas = listOf(
        // Class 9
        FormulaItem("Equations of Motion", "v = u + at  |  s = ut + ½at²  |  v² - u² = 2as", "Uniform acceleration motion", "Science", "Motion", "Class 9"),
        FormulaItem("Heron's Formula", "Area = √[s(s-a)(s-b)(s-c)],  s = (a+b+c)/2", "Triangle area from 3 sides", "Maths", "Heron's Formula", "Class 9"),
        FormulaItem("Universal Gravitation", "F = G·M·m / r²  |  g = GM / R²", "G = 6.67 × 10⁻¹¹ N·m²/kg²", "Science", "Gravitation", "Class 9"),

        // Class 10
        FormulaItem("Quadratic Formula", "x = [-b ± √(b² - 4ac)] / 2a", "D = b² - 4ac (Discriminant)", "Maths", "Quadratic Equations", "Class 10"),
        FormulaItem("AP nth Term & Sum", "an = a + (n-1)d  |  Sn = (n/2)[2a + (n-1)d]", "a = First term, d = Common difference", "Maths", "Arithmetic Progressions", "Class 10"),
        FormulaItem("Trigonometric Identities", "sin²θ + cos²θ = 1  |  1 + tan²θ = sec²θ", "1 + cot²θ = cosec²θ", "Maths", "Trigonometry", "Class 10"),
        FormulaItem("Mirror & Lens Formula", "1/f = 1/v + 1/u (Mirror)  |  1/f = 1/v - 1/u (Lens)", "Power P = 1/f (in meters)", "Science", "Light", "Class 10"),
        FormulaItem("Ohm's Law & Joule Heating", "V = I·R  |  H = I²·R·t  |  P = V·I", "R = ρ(L/A)", "Science", "Electricity", "Class 10"),

        // Class 11
        FormulaItem("Projectile Range & Max Height", "H = u²sin²θ / 2g  |  R = u²sin2θ / g", "Max range at θ = 45°", "Physics", "Motion in a Plane", "Class 11"),
        FormulaItem("Escape Velocity", "ve = √(2GM / R) = √(2gR)", "Earth ke liye ~ 11.2 km/s", "Physics", "Gravitation", "Class 11"),
        FormulaItem("Ideal Gas & First Law", "PV = nRT  |  ΔQ = ΔU + ΔW", "R = 8.314 J/mol·K", "Physics", "Thermodynamics", "Class 11"),
        FormulaItem("Molarity & Molality", "M = n / V(L)  |  m = n / W_solvent(kg)", "Molality temp-independent hai", "Chemistry", "Mole Concept", "Class 11"),

        // Class 12 SPECIAL COMPLETE FORMULA VAULT
        FormulaItem("Coulomb's Law & Electric Field", "F = k·q₁q₂ / r²  |  E = k·q / r²", "k = 1/(4πε₀) = 9 × 10⁹ N·m²/C²", "Physics", "Electric Charges & Fields", "Class 12"),
        FormulaItem("Gauss's Law & Dipole", "Φ = q_in / ε₀  |  E_axial = 2kp / r³  |  τ = pE sinθ", "Dipole moment p = q × 2a", "Physics", "Electric Charges & Fields", "Class 12"),
        FormulaItem("Capacitance & Energy", "C = ε₀A / d  |  U = ½CV² = Q² / 2C", "Series: 1/C = 1/C₁ + 1/C₂ | Parallel: C = C₁+C₂", "Physics", "Potential & Capacitance", "Class 12"),
        FormulaItem("Current, Drift & Kirchhoff", "I = n·e·A·vd  |  vd = (eE/m)τ  |  R = ρL/A", "Wheatstone balance: P/Q = R/S", "Physics", "Current Electricity", "Class 12"),
        FormulaItem("Biot-Savart & Lorentz Force", "dB = (μ₀/4π)(I dl sinθ / r²)  |  F = q(v × B) + qE", "Cyclotron radius r = mv / qB", "Physics", "Magnetism", "Class 12"),
        FormulaItem("Faraday & LCR Resonance", "e = -dΦ/dt  |  Z = √[R² + (XL - XC)²]  |  f₀ = 1/[2π√(LC)]", "Power P_avg = V_rms·I_rms·cosφ", "Physics", "EMI & AC", "Class 12"),
        FormulaItem("Lens Maker & Prism Formula", "1/f = (μ-1)(1/R₁ - 1/R₂)  |  μ = sin[(A+δm)/2] / sin(A/2)", "Magnification m = v/u (Lens)", "Physics", "Ray & Wave Optics", "Class 12"),
        FormulaItem("YDSE Interference Fringe", "β = λD / d  |  I = I₁ + I₂ + 2√(I₁I₂)cosφ", "Path diff Δx = nλ (Constructive)", "Physics", "Ray & Wave Optics", "Class 12"),
        FormulaItem("Photoelectric & de Broglie", "hν = φ₀ + K_max  |  λ = h / mv = h / √(2mK)", "λ(electron) = 12.27 / √V Å", "Physics", "Dual Nature & Atoms", "Class 12"),
        FormulaItem("Bohr Radius & Energy", "rn = 0.529 × (n²/Z) Å  |  En = -13.6 × (Z²/n²) eV", "Half-life T₁/₂ = 0.693 / λ", "Physics", "Dual Nature & Atoms", "Class 12"),
        FormulaItem("Solutions & Colligative", "ΔTb = i·Kb·m  |  ΔTf = i·Kf·m  |  π = i·C·R·T", "Raoult's Law: P = P₁°x₁ + P₂°x₂", "Chemistry", "Solutions", "Class 12"),
        FormulaItem("Nernst & Faraday Electrochem", "E = E° - (0.0591/n) log Q  |  ΔG° = -nFE°", "Kohlrausch: Λ°m = ν₊λ°₊ + ν₋λ°₋", "Chemistry", "Electrochemistry", "Class 12"),
        FormulaItem("First Order Kinetics & Arrhenius", "k = (2.303/t) log(a/(a-x))  |  t₁/₂ = 0.693/k  |  k = A·e^(-Ea/RT)", "Zero order t₁/₂ = [R]₀ / 2k", "Chemistry", "Chemical Kinetics", "Class 12"),
        FormulaItem("Matrices & Inverse", "A⁻¹ = adj(A) / |A|  |  A·adj(A) = |A|·I", "Unique solution when |A| ≠ 0", "Maths", "Matrices & Determinants", "Class 12"),
        FormulaItem("Key Derivatives", "d/dx(sin⁻¹x) = 1/√(1-x²)  |  d/dx(tan⁻¹x) = 1/(1+x²)", "d/dx(e^x) = e^x | d/dx(ln x) = 1/x", "Maths", "Continuity & Diff", "Class 12"),
        FormulaItem("Standard Integrals", "∫dx/(x²+a²) = (1/a)tan⁻¹(x/a)  |  ∫u·v dx = u∫v - ∫(u'∫v)", "King Property: ∫₀ᵃ f(x)dx = ∫₀ᵃ f(a-x)dx", "Maths", "Integrals", "Class 12"),
        FormulaItem("Linear Differential Equation", "dy/dx + Py = Q  =>  y·IF = ∫(Q·IF)dx + C", "Integrating Factor IF = e^(∫P dx)", "Maths", "Differential Equations", "Class 12"),
        FormulaItem("Vectors & Shortest Distance", "a·b = |a||b|cosθ  |  d = |(a₂-a₁)·(b₁×b₂)| / |b₁×b₂|", "Perpendicular iff a·b = 0", "Maths", "Vectors & 3D", "Class 12"),
        FormulaItem("Bayes' Theorem", "P(Ei|A) = [P(Ei)·P(A|Ei)] / Σ[P(Ej)·P(A|Ej)]", "Total probability P(A) = Σ P(Ej)P(A|Ej)", "Maths", "Probability", "Class 12")
    )

    val quizzes = listOf(
        StudyQuestion("Class 9: If a triangle has sides 3 cm, 4 cm, 5 cm, what is its area by Heron's formula?", listOf("6 cm²", "12 cm²", "10 cm²", "15 cm²"), 0, "Heron's Formula", "Class 9"),
        StudyQuestion("Class 9: SI unit of Momentum (p = m×v) kya hai?", listOf("kg·m/s²", "kg·m/s", "N·m", "Joule"), 1, "Force & Laws", "Class 9"),
        StudyQuestion("Class 10: Ohm's Law me agar Resistance double ho aur Voltage constant ho, toh Current kitna hoga?", listOf("Double", "Half (Aadha)", "4 times", "Same"), 1, "Electricity", "Class 10"),
        StudyQuestion("Class 10: Pure water ka pH value kya hota hai?", listOf("0", "5", "7", "14"), 2, "Acids, Bases and Salts", "Class 10"),
        StudyQuestion("Class 11: Projectile motion me maximum range kis angle par milti hai?", listOf("30°", "45°", "60°", "90°"), 1, "Motion in a Plane", "Class 11"),
        StudyQuestion("Class 11: Kaunsi concentration term temperature se independent hoti hai?", listOf("Molarity", "Normality", "Molality", "Volume %"), 2, "Mole Concept", "Class 11"),
        StudyQuestion("Class 12: Electric Flux (Φ) ki SI unit kya hai?", listOf("N/C", "N·m²/C", "J/C", "A·m"), 1, "Electric Charges & Fields", "Class 12"),
        StudyQuestion("Class 12: First-order reaction ka half-life (t₁/₂) kis par depend karta hai?", listOf("Initial concentration", "Sirf Rate constant (k)", "Pressure", "Volume"), 1, "Chemical Kinetics", "Class 12"),
        StudyQuestion("Class 12: Series LCR circuit me resonance par Impedance (Z) kitna hota hai?", listOf("XL + XC", "Zero", "Minimum (Z = R)", "Infinite"), 2, "EMI & AC", "Class 12"),
        StudyQuestion("Class 12: YDSE me fringe width (β) aur slit separation (d) me kya relation hai?", listOf("β ∝ d", "β ∝ 1/d", "β ∝ d²", "Independent"), 1, "Ray & Wave Optics", "Class 12"),
        StudyQuestion("Class 12: ∫₀^(π/2) sin(x) / [sin(x) + cos(x)] dx ki value kya hoti hai?", listOf("0", "π/2", "π/4", "1"), 2, "Integrals", "Class 12")
    )
}
