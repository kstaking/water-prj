# Water Glass Eclipse RCP Application

This repository contains a small Eclipse RCP desktop application written in Java. The UI shows a stylized glass; each mouse click inside the glass raises the water level with a short animation. A Reset action empties the glass.

## Project Structure

- `com.example.waterglass.core`: fill-state model and shared configuration
- `com.example.waterglass.app`: Eclipse RCP plugin with the workbench, view, and custom SWT canvas
- `com.example.waterglass.tests`: Eclipse test plugin covering the core fill logic
- `com.example.waterglass.feature`: feature used by the product
- `com.example.waterglass.repository`: Tycho repository/product assembly module

## Running In Eclipse

Use PDE import first. This repository now includes classic Eclipse project metadata in addition to Maven/Tycho files.

1. Ensure Eclipse has PDE support installed.
2. Import the module folders as existing projects:
   - `com.example.waterglass.core`
   - `com.example.waterglass.app`
   - `com.example.waterglass.tests`
   - `com.example.waterglass.feature`
   - `com.example.waterglass.repository`
3. Open `com.example.waterglass.app/WaterGlass.product` with `Product Configuration`.
4. Launch the product as an Eclipse application.

If you prefer Maven import, import from the repository root after PDE is installed, but PDE-style project import is the more reliable path for launching the product inside Eclipse.

## Building

The project is set up for Maven + Tycho builds:

```bash
mvn clean verify
```

If Maven is not installed on the machine, install it first and then run the command from the repository root.
