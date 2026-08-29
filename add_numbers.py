#!/usr/bin/env python3
"""
Simple program to add two numbers
"""

def add_numbers(a, b):
    """
    Add two numbers and return the result
    
    Args:
        a: First number
        b: Second number
    
    Returns:
        The sum of a and b
    """
    return a + b


if __name__ == "__main__":
    # Example usage
    num1 = 10
    num2 = 20
    
    result = add_numbers(num1, num2)
    print(f"The sum of {num1} and {num2} is: {result}")
