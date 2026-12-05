
from pathlib import Path

from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.pdfgen import canvas


ROOT = Path(__file__).resolve().parents[1]

OUTPUT = ROOT / "backend" / "demo-cvs"

OUTPUT.mkdir(parents=True, exist_ok=True)


def create_cv(filename, name, roll_number,
              cgpa, specialisation, skills, project):

    path = OUTPUT / filename

    pdf = canvas.Canvas(str(path), pagesize=A4)

    width, height = A4

    pdf.setTitle(f"{name} - Demonstration CV")

    pdf.setAuthor("Academic ERP Demonstration")

    # Header

    pdf.setFillColor(colors.HexColor("#17365D"))

    pdf.rect(
        0, height - 115,
        width, 115,
        fill=1, stroke=0
    )

    pdf.setFillColor(colors.white)

    pdf.setFont("Helvetica-Bold", 25)

    pdf.drawString(45, height - 50, name)

    pdf.setFont("Helvetica", 12)

    pdf.drawString(
        45, height - 74,
        f"M.Tech CSE | {roll_number}"
    )

    pdf.drawString(
        45, height - 94,
        "Synthetic academic demonstration"
    )

    y = height - 155

    def section(title, lines):

        nonlocal y

        pdf.setFillColor(
            colors.HexColor("#17365D")
        )

        pdf.setFont("Helvetica-Bold", 14)

        pdf.drawString(45, y, title)

        y -= 12

        pdf.setStrokeColor(
            colors.HexColor("#BCCCDC")
        )

        pdf.line(45, y, width - 45, y)

        y -= 22

        pdf.setFillColor(colors.black)

        pdf.setFont("Helvetica", 11)

        for line in lines:

            pdf.drawString(45, y, line)

            y -= 19

        y -= 20

    section("Education", [
        "M.Tech in Computer Science and Engineering",
        "Academic ERP Demonstration Institute",
        f"CGPA: {cgpa}/10",
        f"Specialisation: {specialisation}"
    ])

    section("Technical Skills", skills)

    section("Academic Project", project)

    section("Declaration", [
        "This document contains synthetic information.",
        "It is intended only for software demonstration."
    ])

    pdf.setFillColor(colors.grey)

    pdf.setFont("Helvetica", 9)

    pdf.drawString(
        45, 35,
        "DEMO DOCUMENT - NOT A REAL STUDENT CV"
    )

    pdf.showPage()

    pdf.save()

    print(f"Created {path}")


create_cv(

    "DEMO002.pdf",

    "Rahul Kumar",

    "DEMO002",

    "8.70",

    "Theory & Systems",

    [
        "Programming: Java, Python, C",
        "Networking: TCP/IP, routing fundamentals",
        "Tools: Linux, Git, Wireshark"
    ],

    [
        "Network Monitoring System",
        "Developed a prototype for monitoring network traffic",
        "and identifying connectivity failures."
    ]
)


create_cv(

    "DEMO013.pdf",

    "Neha Verma",

    "DEMO013",

    "9.60",

    "Data Science",

    [
        "Programming: Python, Java",
        "Machine Learning: Classification and clustering",
        "Tools: Pandas, NumPy, scikit-learn"
    ],

    [
        "Academic Performance Analysis",
        "Developed a predictive model using synthetic",
        "academic performance datasets."
    ]
)
