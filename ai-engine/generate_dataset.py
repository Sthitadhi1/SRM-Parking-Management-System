from app.main import DATA_PATH, generate_dataset

if __name__ == "__main__":
    DATA_PATH.parent.mkdir(parents=True, exist_ok=True)
    df = generate_dataset(3000)
    df.to_csv(DATA_PATH, index=False)
    print(f"Generated {len(df)} smart parking training rows at {DATA_PATH}")
