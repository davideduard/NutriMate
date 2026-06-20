import json

def load_restaurants(filename="restaurants_data.json"):
    with open(filename, "r", encoding="utf-8") as file:
        restaurants = json.load(file)
    return restaurants

def main():
    restaurants = load_restaurants()
    print(len(restaurants))

if __name__ == "__main__":
    main()