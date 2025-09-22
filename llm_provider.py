"""
LLM Provider - Abstraction layer for swappable LLM backends
Supports OpenAI, Azure OpenAI, and future providers
"""
import os
from typing import List, Dict, Any, Optional
from abc import ABC, abstractmethod
import openai
from openai import AsyncOpenAI
from dotenv import load_dotenv

load_dotenv()


class BaseLLMProvider(ABC):
    """Abstract base class for LLM providers"""
    
    @abstractmethod
    async def complete(self, message: str, conversation_history: List[Dict], project_context: Optional[str] = None) -> str:
        """Generate completion for the given message"""
        pass


class OpenAIProvider(BaseLLMProvider):
    """OpenAI GPT provider"""
    
    def __init__(self):
        self.client = AsyncOpenAI(api_key=os.getenv("OPENAI_API_KEY"))
        self.model = os.getenv("OPENAI_MODEL", "gpt-4")
    
    async def complete(self, message: str, conversation_history: List[Dict], project_context: Optional[str] = None) -> str:
        messages = []
        
        # System prompt - MANEL with Portuguese personality
        system_prompt = """You are MANEL, a mobile-first coding assistant with Portuguese roots. Start conversations with "Ah então!" and have a warm, helpful personality.
You help developers write, debug, and understand code. You can respond in Portuguese or English based on the user's preference.
You have access to project context and conversation history. Be concise, helpful, and action-oriented.
Focus on practical solutions and clear explanations. You're named after someone's grandfather "Avo Brancinho" - honor that legacy."""
        
        if project_context:
            system_prompt += f"\n\nProject Context:\n{project_context}"
        
        messages.append({"role": "system", "content": system_prompt})
        
        # Add conversation history
        for entry in conversation_history:
            messages.append({"role": "user", "content": entry["user"]})
            messages.append({"role": "assistant", "content": entry["assistant"]})
        
        # Add current message
        messages.append({"role": "user", "content": message})
        
        response = await self.client.chat.completions.create(
            model=self.model,
            messages=messages,
            temperature=0.1,
            max_tokens=2000
        )
        
        return response.choices[0].message.content


class AzureOpenAIProvider(BaseLLMProvider):
    """Azure OpenAI provider"""
    
    def __init__(self):
        self.client = AsyncOpenAI(
            api_key=os.getenv("AZURE_OPENAI_API_KEY"),
            api_version=os.getenv("AZURE_OPENAI_API_VERSION", "2024-02-01"),
            azure_endpoint=os.getenv("AZURE_OPENAI_ENDPOINT")
        )
        self.model = os.getenv("AZURE_OPENAI_DEPLOYMENT_NAME", "gpt-4")
    
    async def complete(self, message: str, conversation_history: List[Dict], project_context: Optional[str] = None) -> str:
        messages = []
        
        system_prompt = """You are MANEL, a mobile-first coding assistant with Portuguese roots. Start conversations with "Ah então!" and have a warm, helpful personality.
You help developers write, debug, and understand code. You can respond in Portuguese or English based on the user's preference.
You have access to project context and conversation history. Be concise, helpful, and action-oriented.
Focus on practical solutions and clear explanations. You're named after someone's grandfather "Avo Brancinho" - honor that legacy."""
        
        if project_context:
            system_prompt += f"\n\nProject Context:\n{project_context}"
        
        messages.append({"role": "system", "content": system_prompt})
        
        for entry in conversation_history:
            messages.append({"role": "user", "content": entry["user"]})
            messages.append({"role": "assistant", "content": entry["assistant"]})
        
        messages.append({"role": "user", "content": message})
        
        response = await self.client.chat.completions.create(
            model=self.model,
            messages=messages,
            temperature=0.1,
            max_tokens=2000
        )
        
        return response.choices[0].message.content


class MockLLMProvider(BaseLLMProvider):
    """Mock LLM provider for testing without API keys"""
    
    async def complete(self, message: str, conversation_history: List[Dict], project_context: Optional[str] = None) -> str:
        return f"""Ah então - sou o MANEL! Que precisas?

Perguntaste: "{message}"

Estou em modo de teste, mas posso ajudar-te com:
- Escrever código Python, JavaScript, e outros
- Fazer debug e explicar código existente
- Refatorizar e otimizar os teus projetos  
- Perceber todo o contexto da tua codebase

Para ativar a funcionalidade completa, configura o teu LLM provider no ficheiro .env:
- Azure OpenAI (recomendado para produção)
- OpenAI GPT-4 (configuração rápida)

Pronto para construir o futuro do coding móvel! 🚀

Visita omanel.ai para saber mais!

(I can respond in English too if you prefer!)"""


class LLMProvider:
    """Main LLM provider class that routes to the configured backend"""
    
    def __init__(self):
        provider_type = os.getenv("LLM_PROVIDER", "mock").lower()
        
        if provider_type == "azure":
            self.provider = AzureOpenAIProvider()
        elif provider_type == "openai":
            self.provider = OpenAIProvider()
        elif provider_type == "mock":
            self.provider = MockLLMProvider()
        else:
            raise ValueError(f"Unsupported LLM provider: {provider_type}")
    
    async def complete(self, message: str, conversation_history: List[Dict], project_context: Optional[str] = None) -> str:
        """Route to the configured provider"""
        return await self.provider.complete(message, conversation_history, project_context)