from rest_framework import generics, permissions
from .models import FoodLog
from .serializers import FoodLogSerializer
from onchef_backend.users.permissions import IsOwnerOrReadOnly

class FoodLogListCreateView(generics.ListCreateAPIView):
    """List all food logs for current user or create new food log"""
    
    serializer_class = FoodLogSerializer
    permission_classes = [permissions.IsAuthenticated]
    
    def get_query set(self):
        """Return only food logs belonging to the current user"""
        user = self.request.user
        query set = FoodLog.objects.filter(user=user)
        
        # Optional filtering by date
        date = self.request.query_params.get('date')
        if date:
            query set = query set.filter(date=date)
        
        # Optional filtering by meal type
        meal_type = self.request.query_params.get('meal_type')
        if meal_type:
            query set = query set.filter(meal_type=meal_type)
        
        return query set
    
    def perform_create(self, serializer):
        """Save the food log with the current user"""
        serializer.save(user=self.request.user)

class FoodLogDetailView(generics.RetrieveUpdateDestroyAPIView):
    """Retrieve, update or delete a specific food log"""
    
    query set = FoodLog.objects.all()
    serializer_class = FoodLogSerializer
    permission_classes = [permissions.IsAuthenticated, IsOwnerOrReadOnly]
    
    def get_query set(self):
        """Ensure users can only access their own food logs"""
        return FoodLog.objects.filter(user=self.request.user)