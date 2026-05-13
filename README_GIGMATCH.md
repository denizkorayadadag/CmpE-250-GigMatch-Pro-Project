# GigMatch Pro - Freelancer Marketplace Platform

## Overview
GigMatch Pro is a digital platform that connects customers with qualified freelancers offering various services. The system efficiently manages user profiles, service offerings, ratings, and job assignments using optimized data structures.

## Core Features

### User Types

#### Customers
- Register with unique ID
- Browse available freelancers by service type
- Hire freelancers for specific services
- Rate freelancers after job completion
- Manage their freelancer blacklist

#### Freelancers
- Register with unique ID and service specialization
- Define pricing for their services
- Build skill profile across 5 dimensions
- Accept and complete jobs
- Handle availability and burnout states
- Receive ratings and build reputation

### Skill Profile System
Each freelancer has a skill profile with 5 key dimensions:
- **Technical Proficiency**: Expertise in the craft/field
- **Communication**: Ability to interact with clients
- **Creativity**: Innovation and problem-solving
- **Efficiency**: Speed and productivity
- **Attention**: Attention to detail and quality

Each service type requires different skill weightings. For example:
- **Web Development**: High technical proficiency, communication, efficiency
- **Graphic Design**: High creativity, communication, technical skills
- **Tutoring**: High communication, technical proficiency, attention
- **Data Entry**: High efficiency and attention to detail

### Available Services
1. **Paint** - Interior/exterior painting services
2. **Web Development** - Website and web application development
3. **Graphic Design** - Visual design and branding
4. **Data Entry** - Data input and processing
5. **Tutoring** - Educational instruction
6. **Cleaning** - Professional cleaning services
7. **Writing** - Content creation and copywriting
8. **Photography** - Photo and image services
9. **Plumbing** - Plumbing repairs and installations
10. **Electrical** - Electrical work and installations

## System Architecture

### Key Classes

**User (Base Class)**
- Common properties for all users
- Parent class for Customer and Freelancer

**Customer**
- Manages profile and preferences
- Maintains personal blacklist of freelancers
- Tracks hiring history

**Freelancer**
- Extended User with service and skills
- Tracks rating, completed jobs, cancellations
- Manages availability and burnout status
- Handles service changes and pending requests

**Service**
- Defines skill profile requirements for each service type
- Validates service types
- Maps services to required competencies

**SkillProfile**
- Stores 5-dimensional skill assessment
- Evaluated against service requirements

### Data Structures

**HashTable (Custom Implementation)**
- Used for O(1) average lookup of customers and freelancers
- Capacity: 100,003 entries
- Efficient ID-based searches

**MaxHeap (Custom Implementation)**
- One heap per service type
- Ranks freelancers by composite score
- Enables quick identification of best-fit professionals
- Composite score combines rating, skills, and availability

### Workflow

1. **Registration**: Customers and freelancers register independently
2. **Service Search**: Customers search for available freelancers by service type
3. **Matching**: System ranks freelancers by composite score (skills + rating)
4. **Hiring**: Customer hires freelancer; job begins
5. **Completion**: Freelancer completes work
6. **Rating**: Customer rates freelancer's performance
7. **Reputation**: Rating updates freelancer's overall profile

## Performance Characteristics

- **User Lookup**: O(1) average via HashTable
- **Service Search**: O(log n) for heap extraction
- **Rating Update**: O(log n) heap re-balancing
- **Blacklist Checks**: O(1) via HashTable

## Platform Rules

- Users cannot register with duplicate IDs
- Freelancers can only offer one service type at a time
- Rating calculations impact freelancer visibility
- Burnout status affects availability
- Platform maintains global blacklists for problematic users
- Monthly metrics track performance and reliability
