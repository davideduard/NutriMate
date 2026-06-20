import json
import requests
import os
from dotenv import load_dotenv

load_dotenv()
BOLT_FOOD_PERSONAL_API_KEY = os.getenv("BOLT_FOOD_PERSONAL_API_KEY")

headers = {
    "Authorization": BOLT_FOOD_PERSONAL_API_KEY,
}

params = {
    "screen_id":"930003",
    "city_id":"325",
    "version":"FW.1.111",
    "language":"ro-RO",
    "session_id":"5427bdc7-eac0-40d2-a53c-8c7e93fbf785eater178102957",
    "distinct_id":"delivery-82171972",
    "device_name":"web",
    "device_os_version":"web",
    "deviceId":"5427bdc7-eac0-40d2-a53c-8c7e93fbf785",
    "deviceType":"web"
}

def retrieve_restaurants_from_bolt_food(url, headers, params):
    print("Sending request to Bolt Food API...")
    response = requests.get(url, headers=headers, params=params)
    print("Status Code:", response.status_code)
    response.raise_for_status()
    return response.json()

def get_restaurants(data):
    restaurants = []
    providers = data.get("data", {}).get("providers", {}).get("data", {})
    for provider_id, provider_info in providers.items():
        restaurant = {
            "name": provider_info.get("name"),
            "id": provider_info.get("id")
        }
        restaurants.append(restaurant)
    return restaurants
    
def main():
    url = "https://deliveryuser.live.boltsvc.net/deliveryClient/getScreenContent"
    data = retrieve_restaurants_from_bolt_food(url, headers, params)
    restaurants = get_restaurants(data)
    print(restaurants)

    with open("restaurants_data.json", "w") as file:
        json.dump(restaurants, file, ensure_ascii=False, indent=2)

if __name__ == "__main__":
    main()