# Data Import Scripts

This directory contains scripts for importing the crime data into MongoDB Atlas.

## Setup Instructions

1. Create a MongoDB Atlas account at https://www.mongodb.com/cloud/atlas
2. Create a new cluster (free tier is sufficient for development)
3. Create a database user with read/write permissions
4. Get your connection string from MongoDB Atlas
5. Create a `.env` file in the project root with the following content:
   ```
   MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/crime_data?retryWrites=true&w=majority
   ```
   Replace `<username>`, `<password>`, and `<cluster>` with your actual MongoDB Atlas credentials.

## Installing Dependencies

```bash
pip install -r requirements.txt
```

## Running the Import Script

```bash
python import_data.py
```

## Database Structure

The script will create the following collections:

1. `crimes` - Main collection containing all crime data
   - Indexed on STATE/UT and YEAR
   - Contains all crime statistics

2. `states` - List of all states/UTs
   - Indexed on STATE/UT
   - Used for quick state lookups

3. `yearly_stats` - List of all years
   - Indexed on YEAR
   - Used for quick year lookups

## Error Handling

The script includes comprehensive error handling and logging:
- Connection errors
- Data processing errors
- Import errors

Check the console output for detailed logs during the import process.

## Security Notes

- Never commit the `.env` file to version control
- Keep your MongoDB credentials secure
- Use environment variables for sensitive data
- Consider using MongoDB Atlas IP whitelist for additional security 




```#!/usr/bin/env python3

import pandas as pd
from pymongo import MongoClient
import os
from dotenv import load_dotenv
import logging

# Set up logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

def load_environment():
    """Load environment variables from .env file"""
    load_dotenv()
    return os.getenv('MONGODB_URI')

def connect_to_mongodb(uri):
    """Establish connection to MongoDB Atlas"""
    try:
        client = MongoClient(uri)
        db = client['crime_data']
        logger.info("Successfully connected to MongoDB Atlas")
        return db
    except Exception as e:
        logger.error(f"Failed to connect to MongoDB: {str(e)}")
        raise

def process_csv_data(file_path):
    """Read and process the CSV file"""
    try:
        df = pd.read_csv(file_path)
        logger.info(f"Successfully read CSV file: {file_path}")
        return df
    except Exception as e:
        logger.error(f"Failed to read CSV file: {str(e)}")
        raise

def create_collections(db):
    """Create necessary collections with indexes"""
    collections = {
        'crimes': [
            ('STATE/UT', 1),
            ('YEAR', 1)
        ],
        'states': [
            ('STATE/UT', 1)
        ],
        'yearly_stats': [
            ('YEAR', 1)
        ]
    }
    
    for collection, indexes in collections.items():
        if collection not in db.list_collection_names():
            db.create_collection(collection)
            for field, direction in indexes:
                db[collection].create_index([(field, direction)])
            logger.info(f"Created collection: {collection} with indexes")

def import_data(db, df):
    """Import data into MongoDB collections"""
    try:
        # Convert DataFrame to list of dictionaries
        records = df.to_dict('records')
        
        # Insert into crimes collection
        db.crimes.insert_many(records)
        logger.info(f"Inserted {len(records)} records into crimes collection")
        
        # Create states collection
        states = df['STATE/UT'].unique()
        state_records = [{'STATE/UT': state} for state in states]
        db.states.insert_many(state_records)
        logger.info(f"Inserted {len(states)} records into states collection")
        
        # Create yearly_stats collection
        years = df['YEAR'].unique()
        year_records = [{'YEAR': int(year)} for year in years]
        db.yearly_stats.insert_many(year_records)
        logger.info(f"Inserted {len(years)} records into yearly_stats collection")
        
    except Exception as e:
        logger.error(f"Failed to import data: {str(e)}")
        raise

def main():
    """Main function to orchestrate the data import process"""
    try:
        # Load MongoDB URI from environment
        uri = load_environment()
        if not uri:
            raise ValueError("MONGODB_URI not found in environment variables")
        
        # Connect to MongoDB
        db = connect_to_mongodb(uri)
        
        # Create collections
        create_collections(db)
        
        # Process CSV data
        df = process_csv_data('Crime_in_India.csv')
        
        # Import data
        import_data(db, df)
        
        logger.info("Data import completed successfully")
        
    except Exception as e:
        logger.error(f"Data import failed: {str(e)}")
        raise

if __name__ == "__main__":
    main() ```