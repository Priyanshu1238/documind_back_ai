# ---------- STEP 1: Base image ----------
FROM openjdk:17-jdk-slim

# ---------- STEP 2: Install Python ----------
RUN apt-get update && apt-get install -y python3 python3-pip

# ---------- STEP 3: Set working directory ----------
WORKDIR /app

# ---------- STEP 4: Copy entire project ----------
COPY . .

# ---------- STEP 5: Install Python dependencies ----------
RUN pip3 install sentence-transformers

# ---------- STEP 6: Build Spring Boot ----------
WORKDIR /app/pdfToQuestion

RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

# ---------- STEP 7: Run application ----------
CMD ["java", "-jar", "target/DocuMind-0.0.1-SNAPSHOT.jar"]