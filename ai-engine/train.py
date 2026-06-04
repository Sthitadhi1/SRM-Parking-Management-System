from app.main import train_model

if __name__ == "__main__":
    model = train_model()
    print(f"Smart parking AI model trained with {model.n_estimators} estimators")
